#!/usr/bin/env bash
# Run inside WSL Ubuntu. Builds a static GNU libiconv for Android arm64 (API 28) and installs it
# into the Windows-side prefix, because bionic's iconv only knows UTF-8/16/32 and ASCII.
set -euo pipefail

WORK=$HOME/gemrb-android
NDK=$WORK/android-ndk-r28c
PREFIX=/mnt/c/dev/gemrb-android-work/prefix
mkdir -p "$WORK"
cd "$WORK"

if [[ ! -d $NDK ]]; then
  curl -sSL --retry 5 -o ndk.zip https://dl.google.com/android/repository/android-ndk-r28c-linux.zip
  unzip -q ndk.zip
  rm ndk.zip
fi

if [[ ! -d libiconv-1.19 ]]; then
  curl -sSL --retry 5 -o libiconv-1.19.tar.gz https://ftp.gnu.org/gnu/libiconv/libiconv-1.19.tar.gz
  tar -xzf libiconv-1.19.tar.gz
fi

TC=$NDK/toolchains/llvm/prebuilt/linux-x86_64/bin
cd libiconv-1.19
make distclean >/dev/null 2>&1 || true
./configure --host=aarch64-linux-android --prefix="$WORK/iconv-prefix" \
  --enable-static --disable-shared --disable-nls --with-pic \
  CC="$TC/aarch64-linux-android28-clang" AR="$TC/llvm-ar" RANLIB="$TC/llvm-ranlib" \
  CFLAGS="-O2 -fPIC" > ../iconv-configure.log 2>&1
make -j"$(nproc)" > ../iconv-build.log 2>&1
make install > ../iconv-install.log 2>&1

mkdir -p "$PREFIX/lib" "$PREFIX/include/libiconv"
cp "$WORK/iconv-prefix/lib/libiconv.a" "$WORK/iconv-prefix/lib/libcharset.a" "$PREFIX/lib/"
cp "$WORK/iconv-prefix/include/"*.h "$PREFIX/include/libiconv/"
ls -l "$PREFIX/lib/libiconv.a" "$PREFIX/include/libiconv/"
