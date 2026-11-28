#!/usr/bin/env bash
# Cross-compiles GemRB's native dependencies for Android arm64 into $W/prefix.
set -euo pipefail
export MSYS_NO_PATHCONV=1

W=C:/dev/gemrb-android-work
SDK=C:/Android/Sdk
NDK=$SDK/ndk/28.2.13676358
CMAKE=$SDK/cmake/3.30.5/bin/cmake.exe
NINJA=$SDK/cmake/3.30.5/bin/ninja.exe
PREFIX=$W/prefix
API=28

common=(
  -G Ninja
  -DCMAKE_MAKE_PROGRAM=$NINJA
  -DCMAKE_TOOLCHAIN_FILE=$NDK/build/cmake/android.toolchain.cmake
  -DANDROID_ABI=arm64-v8a
  -DANDROID_PLATFORM=android-$API
  -DANDROID_STL=c++_shared
  -DCMAKE_BUILD_TYPE=Release
  -DCMAKE_INSTALL_PREFIX=$PREFIX
  -DCMAKE_PREFIX_PATH=$PREFIX
  -DCMAKE_FIND_ROOT_PATH=$PREFIX
  -DCMAKE_POSITION_INDEPENDENT_CODE=ON
  -DCMAKE_POLICY_VERSION_MINIMUM=3.5
)

build() {
  local name=$1 src=$2; shift 2
  echo "=== $name"
  "$CMAKE" -S "$src" -B "$W/build/$name" "${common[@]}" "$@" > "$W/build/$name.configure.log" 2>&1 \
    || { tail -30 "$W/build/$name.configure.log"; exit 1; }
  "$CMAKE" --build "$W/build/$name" --target install > "$W/build/$name.build.log" 2>&1 \
    || { tail -40 "$W/build/$name.build.log"; exit 1; }
  echo "ok"
}

S=$W/src
only=${1:-all}
[[ $only == all || $only == sdl ]] && build sdl "$S/SDL2-2.32.10/SDL2-2.32.10" \
  -DSDL_SHARED=ON -DSDL_STATIC=OFF -DSDL_TEST=OFF -DSDL_TESTS=OFF
[[ $only == all || $only == openal ]] && build openal "$S/openal-soft-1.24.3/openal-soft-1.24.3" \
  -DLIBTYPE=SHARED -DALSOFT_UTILS=OFF -DALSOFT_EXAMPLES=OFF -DALSOFT_TESTS=OFF -DALSOFT_INSTALL_CONFIG=OFF \
  -DALSOFT_INSTALL_HRTF_DATA=OFF -DALSOFT_INSTALL_AMBDEC_PRESETS=OFF
[[ $only == all || $only == ogg ]] && build ogg "$S/ogg-1.3.6/ogg-1.3.6" \
  -DBUILD_SHARED_LIBS=OFF -DINSTALL_DOCS=OFF -DBUILD_TESTING=OFF
[[ $only == all || $only == vorbis ]] && build vorbis "$S/vorbis-1.3.7/vorbis-1.3.7" \
  -DBUILD_SHARED_LIBS=OFF -DBUILD_TESTING=OFF
[[ $only == all || $only == png ]] && build png "$S/libpng-1.6.59/libpng-1.6.59" \
  -DPNG_SHARED=OFF -DPNG_STATIC=ON -DPNG_TESTS=OFF -DPNG_TOOLS=OFF -DPNG_FRAMEWORK=OFF
[[ $only == all || $only == freetype ]] && build freetype "$S/freetype-2.15.0/freetype-VER-2-15-0" \
  -DBUILD_SHARED_LIBS=OFF -DFT_DISABLE_HARFBUZZ=ON -DFT_DISABLE_BROTLI=ON -DFT_DISABLE_BZIP2=ON -DFT_DISABLE_PNG=ON
echo "=== prefix"
ls "$PREFIX/lib"
