#!/usr/bin/env python3
"""
Checker statis untuk Tanwir Studio (dipakai sebelum commit).
Memeriksa seluruh berkas Kotlin di app/src/main/java:
1. Keseimbangan kurung {, (, [ (string & komentar dilucuti).
2. Import ganda.
3. Linter semantik: simbol top-level & extension dipakai tanpa import,
   ikon Compose tanpa import, dan pola runtime umum
   (collectAsStateWithLifecycle, getValue/setValue, Toast, tween, dsb.).

Pemakaian: python3 tools/check_kotlin.py
"""
import os, re, sys

ROOT = os.path.join(os.path.dirname(__file__), "..",
                    "app", "src", "main", "java", "com", "tanwir", "studio")

def strip_code(text):
    """Buang isi string & komentar memakai [_peta_kode] (posisi tetap sama).

    Kenapa tidak lagi memakai urutan regex lama (string -> /* */ -> //):

    Komentar baris sering memuat pola mime seperti `video/*` (lihat
    MediaLibraryScreen). Regex blok komentar yang dijalankan SEBELUM komentar
    baris akan memasangkan `/*` di dalam komentar itu dengan `*/` puluhan baris
    di bawahnya, sehingga ratusan baris kode ikut terbuang. Akibatnya
    pemeriksaan kurung kurawal memberi hasil palsu ("brace mismatch") padahal
    berkasnya sehat — dan sebaliknya bisa menyembunyikan kesalahan nyata.

    [_peta_kode] membaca berkas sekali jalan sambil memahami string, karakter
    escape, dan kedua bentuk komentar, jadi tidak ada tumpang-tindih seperti itu.
    """
    return _peta_kode(text)

def _peta_kode(text):
    """Salinan teks dengan string/komentar dihapus (posisi tetap sama)."""
    keluar = list(text)
    i, n = 0, len(text)
    while i < n:
        c = text[i]
        if c == '/' and i + 1 < n and text[i+1] == '/':
            j = text.find("\n", i); j = n if j < 0 else j
            for k in range(i, j): keluar[k] = ' '
            i = j
        elif c == '/' and i + 1 < n and text[i+1] == '*':
            j = text.find("*/", i + 2); j = n if j < 0 else j + 2
            for k in range(i, j): keluar[k] = ' '
            i = j
        elif text.startswith('"""', i):
            j = text.find('"""', i + 3); j = n if j < 0 else j + 3
            for k in range(i, j): keluar[k] = ' '
            i = j
        elif c in ('"', "'"):
            q, j = c, i + 1
            while j < n:
                if text[j] == '\\': j += 2; continue
                if text[j] == q: j += 1; break
                j += 1
            for k in range(i, j): keluar[k] = ' '
            i = j
        else:
            i += 1
    return ''.join(keluar)


def state_setelah_init(text):
    """Cari `by mutableStateOf` yang dideklarasikan SETELAH blok `init {` di kelas yang sama.

    Kerusakan yang dicegah (terjadi dua kali sungguhan):
    `init { refresh() }` menjalankan coroutine yang bisa berjalan sebelum
    konstruktor selesai. Properti delegasi yang dideklarasikan setelah init
    masih null saat ditulis -> `NullPointerException: MutableState.setValue on a
    null object reference` dan aplikasi tertutup (PlayerViewModel 0.1.0, lalu
    SettingsViewModel, RemoteViewModel & PlayerViewModel sebelum Iterasi 54).
    """
    kode = _peta_kode(text)
    masalah = []
    for m in re.finditer(r'(?m)^class\s+\w+', text):
        i = m.start()
        while i < len(text) and not (kode[i] == '{'):
            i += 1
        if i >= len(text):
            continue
        depth, j, akhir = 1, i + 1, None
        while j < len(text):
            if kode[j] == '{':
                depth += 1
            elif kode[j] == '}':
                depth -= 1
                if depth == 0:
                    akhir = j
                    break
            j += 1
        if akhir is None:
            continue
        badan = kode[i:akhir]
        init = re.search(r'(?m)^\s*init\s*\{', badan)
        if not init:
            continue
        geser = i + init.start()
        for st in re.finditer(r'\b(?:val|var)\s+(\w+)[^\n]*\bby\s+mutableState(?:Of|ListOf)\b', badan):
            if i + st.start() > geser:
                masalah.append((text.count("\n", 0, i + st.start()) + 1, st.group(1)))
    return masalah


def collect_files():
    out = []
    for dp, _, fs in os.walk(ROOT):
        for f in sorted(fs):
            if f.endswith(".kt"):
                out.append(os.path.join(dp, f))
    return out

def main():
    files = collect_files()
    symbols, exts = {}, set()
    problems = []
    for path in files:
        text = open(path, encoding="utf-8").read()
        rel = os.path.relpath(path, ROOT)
        for baris, nama in state_setelah_init(text):
            problems.append(
                f"{rel}:{baris}: state `{nama}` dideklarasikan setelah blok init "
                f"(pemicu NullPointerException saat init berjalan lebih dulu)"
            )
        # keseimbangan kurung
        s = strip_code(text)
        counts = {c: s.count(c) for c in "{}()[]"}
        if (counts["{"] != counts["}"] or counts["("] != counts[")"]
                or counts["["] != counts["]"]):
            problems.append(f"{rel}: brace mismatch {counts}")
        # interpolasi string yang salah: "$vm.pairCode" hanya menyisipkan objek
        # (menghasilkan "...PlayerViewModel@be2b323.pairCode" di layar pengguna).
        # Ekstensi nama berkas seperti "rekap-$nama.csv" memang disengaja.
        EKSTENSI_SAH = {
            "csv", "json", "zip", "txt", "png", "jpg", "jpeg", "webp", "mp4", "mp3",
            "m4a", "wav", "pdf", "kt", "md", "log", "bin", "db", "xml", "html",
            "apk", "aab", "properties", "ttf", "otf"
        }
        for nomor, isi in enumerate(text.splitlines(), start=1):
            if isi.strip().startswith("//") or isi.strip().startswith("*"):
                continue
            for m in re.finditer(r'\$([A-Za-z_][A-Za-z0-9_]*)\.([A-Za-z_][A-Za-z0-9_]*)', isi):
                if m.group(2).lower() in EKSTENSI_SAH:
                    continue
                problems.append(
                    f"{rel}:{nomor}: interpolasi `\${m.group(1)}.{m.group(2)}` hanya "
                    f"menyisipkan `\${m.group(1)}` (pakai `\${{{m.group(1)}.{m.group(2)}}}`)"
                )

        # anotasi yang terpisah dari deklarasinya oleh KDoc (Iterasi 97).
        # Pola `@Composable` → `/** ... */` → `fun` membuat anotasi menempel ke
        # deklarasi berikutnya: fungsi yang seharusnya @Composable menjadi biasa
        # (dan sebaliknya) -> ribuan galat kompilasi. Sudah dua iterasi
        # terlewatkan karena baru ketahuan di CI.
        baris_kode = text.splitlines()
        for i, isi in enumerate(baris_kode):
            if not re.match(r"\s*@\w+", isi):
                continue
            j = i + 1
            while j < len(baris_kode) and not baris_kode[j].strip():
                j += 1
            if j < len(baris_kode) and baris_kode[j].lstrip().startswith("/**"):
                problems.append(
                    f"{rel}:{i + 1}: anotasi `{isi.strip()}` dipisahkan KDoc dari "
                    f"deklarasinya (letakkan KDoc di atas anotasi)"
                )

        # import ganda
        imps = [l.strip() for l in text.splitlines()
                if l.strip().startswith("import ")]
        for i in sorted({x for x in imps if imps.count(x) > 1}):
            problems.append(f"{rel}: duplikat import {i}")
        pkg = re.search(r'^package\s+([\w\.]+)', text, re.M)
        pkg = pkg.group(1) if pkg else ""
        for m in re.finditer(r'^(?:@\w+(?:\([^)]*\))?\s*)*(?:public\s+|private\s+|internal\s+)?'
                             r'(?:sealed\s+|abstract\s+|data\s+|enum\s+|annotation\s+|value\s+)?'
                             r'(?:class|object|interface)\s+(\w+)', text, re.M):
            symbols.setdefault(m.group(1), set()).add(pkg)
        for m in re.finditer(r'^fun\s+(\w+)(\.)?\s*(\w+)?', text, re.M):
            if m.group(2):
                if m.group(3):
                    exts.add(m.group(3))
                    symbols.setdefault(m.group(3), set()).add(pkg)
            else:
                symbols.setdefault(m.group(1), set()).add(pkg)

    for path in files:
        text = open(path, encoding="utf-8").read()
        rel = os.path.relpath(path, ROOT)
        s = strip_code(text)
        pkg = re.search(r'^package\s+([\w\.]+)', text, re.M)
        pkg = pkg.group(1) if pkg else ""
        imports = set(re.findall(r'^import\s+([\w\.]+)', text, re.M))
        imp_names = {i.rsplit(".", 1)[-1] for i in imports}

        # simbol top-level tanpa import eksak
        for name, pkgs in symbols.items():
            if name == "Companion":
                continue
            if re.search(r'(?<![\w\.])' + name + r'(?=\s*[\.\(\]<{])', s):
                if re.search(r'^(?:@\w+(?:\([^)]*\))?\s*)*(?:public\s+|private\s+|internal\s+)?'
                             r'(?:sealed\s+|abstract\s+|data\s+|enum\s+|annotation\s+|value\s+)?'
                             r'(?:class|object|interface|fun)\s+(?:[\w<>]+\.)?' + name + r'\b',
                             text, re.M):
                    continue
                if name in imp_names or pkg in pkgs:
                    continue
                if not any(p + "." + name in imports for p in pkgs):
                    problems.append(f"{rel}: '{name}' dipakai tanpa import eksak (didefinisi di {sorted(pkgs)})")

        # extension function dipakai sebagai member
        for ext in exts:
            if re.search(r'\.' + ext + r'\s*\(', s):
                if re.search(r'^fun\s+[\w<>]+\.\s*' + ext + r'\b', text, re.M):
                    continue
                if ext in imp_names or pkg in symbols.get(ext, set()):
                    continue
                if not any(p + "." + ext in imports for p in symbols.get(ext, set())):
                    problems.append(f"{rel}: extension '{ext}' dipakai tanpa import")

        # ikon compose
        for m in re.finditer(r'Icons\.AutoMirrored\.Filled\.(\w+)', s):
            want = "androidx.compose.material.icons.automirrored.filled." + m.group(1)
            if want not in imports:
                problems.append(f"{rel}: ikon {m.group(1)} (AutoMirrored) tanpa import")
        for m in re.finditer(r'Icons\.Filled\.(\w+)', s):
            want = "androidx.compose.material.icons.filled." + m.group(1)
            if want not in imports:
                problems.append(f"{rel}: ikon {m.group(1)} tanpa import")

        # pola runtime umum (pemakaian fully-qualified diabaikan)
        checks = [
            (r'(?<![\w\.])by\s+remember\s*[\({]',
             ["androidx.compose.runtime.getValue", "androidx.compose.runtime.setValue",
              "androidx.compose.runtime.remember"]),
            (r'(?<![\w\.])by\s+mutableStateOf\(',
             ["androidx.compose.runtime.getValue", "androidx.compose.runtime.setValue"]),
            (r'(?<![\w\.])collectAsStateWithLifecycle\(',
             ["androidx.lifecycle.compose.collectAsStateWithLifecycle"]),
            (r'\bdecodeFromString\b', ["kotlinx.serialization.decodeFromString"]),
            # Hanya pemanggilan lepas (Json.encodeToString), bukan Base64.encodeToString.
            (r'(?<![\w.])encodeToString\b', ["kotlinx.serialization.encodeToString"]),
            (r'(?<![\w\.])FontWeight\.', ["androidx.compose.ui.text.font.FontWeight"]),
            (r'(?<![\w\.])MaterialTheme\.', ["androidx.compose.material3.MaterialTheme"]),
            (r'(?<![\w\.])LocalContext\.current', ["androidx.compose.ui.platform.LocalContext"]),
            (r'(?<![\w\.])Toast\.makeText', ["android.widget.Toast"]),
            (r'(?<![\w\.])verticalScroll\(', ["androidx.compose.foundation.verticalScroll"]),
            (r'(?<![\w\.])rememberScrollState\(', ["androidx.compose.foundation.rememberScrollState"]),
            (r'(?<![\w\.])LaunchedEffect\(', ["androidx.compose.runtime.LaunchedEffect"]),
            (r'(?<![\w\.])DisposableEffect\(', ["androidx.compose.runtime.DisposableEffect"]),
            (r'(?<![\w\.])AnimatedContent\(', ["androidx.compose.animation.AnimatedContent"]),
            (r'(?<![\w\.])tween\(', ["androidx.compose.animation.core.tween"]),
            (r'(?<![\w\.])LocalAppContainer\.current',
             ["com.tanwir.studio.di.LocalAppContainer"]),
            (r'(?<![\w\.])toColor\(', ["com.tanwir.studio.domain.toColor"]),
            (r'\d\.dp\b', ["androidx.compose.ui.unit.dp"]),
            (r'\d\.sp\b', ["androidx.compose.ui.unit.sp"]),
            (r'\.roundToInt\(', ["kotlin.math.roundToInt"]),
            (r'(?<![\w\.])LinearProgressIndicator\(', ["androidx.compose.material3.LinearProgressIndicator"]),
            (r'(?<![\w\.])rememberNavController\(', ["androidx.navigation.compose.rememberNavController"]),
            (r'(?<![\w\.])detectTapGestures\s*[\({]', ["androidx.compose.foundation.gestures.detectTapGestures"]),
            (r'(?<![\w\.])detectHorizontalDragGestures\(', ["androidx.compose.foundation.gestures.detectHorizontalDragGestures"]),
            (r'(?<![\w\.])onSizeChanged\s*[\({]', ["androidx.compose.ui.layout.onSizeChanged"]),
            (r'(?<![\w\.])CircleShape\b', ["androidx.compose.foundation.shape.CircleShape"]),
            (r'(?<![\w\.])graphicsLayer\s*\{', ["androidx.compose.ui.graphics.graphicsLayer"]),
            (r'(?<![\w\.])clip\(', ["androidx.compose.ui.draw.clip"]),
            (r'(?<![\w\.])AsyncImage\(', ["coil.compose.AsyncImage"]),
            (r'(?<![\w\.])rememberLazyListState\(', ["androidx.compose.foundation.lazy.rememberLazyListState"]),
            (r'(?<![\w\.])ContentScale\.', ["androidx.compose.ui.layout.ContentScale"]),
            (r'\.background\(', ["androidx.compose.foundation.background"]),
            (r'(?<![\w\.])FontFamily\(', ["androidx.compose.ui.text.font.FontFamily"]),
            (r'(?<![\w\.])Icons\.', ["androidx.compose.material.icons.Icons"]),
            (r'(?<![\w\.])TextOverflow\.', ["androidx.compose.ui.text.style.TextOverflow"]),
            (r'(?<![\w\.])lifecycleScope\b', ["androidx.lifecycle.lifecycleScope"]),
            (r'(?<![\w\.])TextButton\(', ["androidx.compose.material3.TextButton"]),
            (r'(?<![\w\.])OutlinedTextField\(', ["androidx.compose.material3.OutlinedTextField"]),
            (r'(?<![\w\.])rememberLauncherForActivityResult\(',
             ["androidx.activity.compose.rememberLauncherForActivityResult"]),
            (r'(?<![\w\.])PickVisualMediaRequest\(', ["androidx.activity.result.PickVisualMediaRequest"]),
            (r'(?<![\w\.])Shapes\b', ["androidx.compose.material3.Shapes"]),
            (r'(?<![\w\.])\.clickable\s*[\({]', ["androidx.compose.foundation.clickable"]),
            (r'(?<![\w\.])\.border\(', ["androidx.compose.foundation.border"]),
            (r'(?<![\w\.])\.size\(', ["androidx.compose.foundation.layout.size"]),
            (r'(?<![\w\.])Box\s*\(', ["androidx.compose.foundation.layout.Box"]),
            (r'(?<![\w\.])File\(', ["java.io.File"]),
            (r'(?<![\w\.])StatFs\(', ["android.os.StatFs"]),
            (r'(?<![\w\.])Uri\.', ["android.net.Uri"]),
        ]
        for pat, needs in checks:
            if re.search(pat, s):
                for need in needs:
                    if need not in imports:
                        problems.append(f"{rel}: {need} hilang dipakai ({pat})")

    # import hanya boleh di awal berkas (setelah package/komentar)
    for path in files:
        rel = os.path.relpath(path, ROOT)
        for lineno, line in enumerate(
                open(path, encoding="utf-8").read().splitlines(), start=1):
            s = line.strip()
            if re.match(r'^import\s+[\w\.]+$', s):
                pass
            elif s.startswith("import"):
                # bukan pernyataan import (mis. importLauncher.launch) -> abaikan
                if re.match(r'^import\s+[\w\.]+$',
                            "import " + s[6:].strip() if s[6:].strip() and
                            re.match(r'^[\w\.]+$', s[6:].strip()) else ""):
                    continue
                continue
            if s.startswith("package "):
                continue
            if re.match(r'^import\s+[\w\.]+$', s):
                continue
        # pemindaian posisi (paket diperlakukan non-kode)
        seen_code = False
        for lineno, line in enumerate(
                open(path, encoding="utf-8").read().splitlines(), start=1):
            s = line.strip()
            if s == "" or s.startswith("//") or s.startswith("/*") or s.startswith("*"):
                continue
            if s.startswith("package "):
                continue
            if s.startswith("@"):
                continue
            if re.match(r'^import\s+[\w\.]+$', s):
                if seen_code:
                    problems.append(f"{rel}: import di tengah berkas (baris {lineno}): {s}")
                continue
            seen_code = True

    print(f"Kotlin files: {len(files)}")
    if problems:
        print("PROBLEMS:", len(problems))
        for p in sorted(set(problems)):
            print(" -", p)
        return 1
    print("OK: struktur & linter semantik hijau")
    return 0

if __name__ == "__main__":
    sys.exit(main())
