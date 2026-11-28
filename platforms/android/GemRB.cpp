// SPDX-FileCopyrightText: 2011 Contributors to the GemRB project <https://gemrb.org>
//
// SPDX-License-Identifier: GPL-2.0-or-later

// GemRB.cpp : Defines the entry point for the application.

#include "AndroidLogger.h"
#include "Interface.h"
#include "PluginMgr.h"

#include "Logging/Logging.h"

#include <SDL.h>
#include <clocale> //language encoding
#include <cstdlib>
#include <unistd.h>

using namespace GemRB;

int main(int argc, char* argv[])
{
	setlocale(LC_ALL, "");
	setenv("GEMRB_DATA", SDL_AndroidGetExternalStoragePath(), 1);

	// Prevent fragmentation of the heap by malloc, see the desktop GemRB.cpp.
	int pagesize = sysconf(_SC_PAGESIZE);
	setenv("MALLOC_TRIM_THRESHOLD_", fmt::format("{}", 5 * pagesize).c_str(), 1);

	AddLogWriter(createAndroidLogger());
	ToggleLogging(true);

	try {
		auto cfg = LoadFromArgs(argc, argv);
		SanityCheck();

		Interface gemrb(std::move(cfg));
		gemrb.Main();
	} catch (CoreInitializationException& cie) {
		Log(FATAL, "Main", "Aborting due to fatal error... {}", cie);
		return GEM_ERROR;
	}

	VideoDriver.reset();
	PluginMgr::Get()->RunCleanup();

	return GEM_OK;
}
