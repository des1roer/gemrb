#!/usr/bin/env bash
# Cross-compiles GemRB (all plugins statically linked) into libmain.so for Android arm64.
set -euo pipefail
export MSYS_NO_PATHCONV=1

W=C:/dev/gemrb-android-work
SDK=C:/Android/Sdk
NDK=$SDK/ndk/28.2.13676358
CMAKE=$SDK/cmake/3.30.5/bin/cmake.exe
NINJA=$SDK/cmake/3.30.5/bin/ninja.exe
PREFIX=$W/prefix
PY=$W/src/python-3.14.10-aarch64-linux-android/prefix
B=$W/build/gemrb

# --fresh: GemRB appends to the cached `plugins` list on every configure, so reconfiguring
# an existing cache links every plugin twice.
if [[ ${1:-} == configure || ! -f $B/build.ninja ]]; then
  "$CMAKE" --fresh -S C:/dev/gemrb -B "$B" -G Ninja \
    -DCMAKE_MAKE_PROGRAM=$NINJA \
    -DCMAKE_TOOLCHAIN_FILE=$NDK/build/cmake/android.toolchain.cmake \
    -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-28 -DANDROID_STL=c++_shared \
    -DCMAKE_BUILD_TYPE=Release \
    -DCMAKE_PREFIX_PATH=$PREFIX -DCMAKE_FIND_ROOT_PATH="$PREFIX;$PY" \
    -DSTATIC_LINK=ON -DSDL_BACKEND=SDL2 -DOPENGL_BACKEND=None \
    -DUSE_SDLMIXER=OFF -DUSE_LIBVLC=OFF -DUSE_TESTS=OFF -DDISABLE_WERROR=ON \
    -DVORBIS_LIBRARY="$PREFIX/lib/libvorbisfile.a;$PREFIX/lib/libvorbis.a;$PREFIX/lib/libogg.a" \
    -DIconv_IS_BUILT_IN=FALSE -DIconv_INCLUDE_DIR=$PREFIX/include/libiconv -DIconv_LIBRARY=$PREFIX/lib/libiconv.a \
    -DPython_INCLUDE_DIR=$PY/include/python3.14 -DPython_LIBRARY=$PY/lib/libpython3.14.so \
    > "$B.configure.log" 2>&1 || { tail -40 "$B.configure.log"; exit 1; }
fi
"$CMAKE" --build "$B" -j 12 > "$B.build.log" 2>&1 || { grep -E "error:|undefined" "$B.build.log" | head -40; exit 1; }
ls -l "$B/gemrb/libmain.so"
