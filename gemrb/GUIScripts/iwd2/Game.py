# SPDX-FileCopyrightText: 2003 Contributors to the GemRB project <https://gemrb.org>
#
# SPDX-License-Identifier: GPL-2.0-or-later

###################################################

import GemRB
import GUICommon
import MessageWindow
from GameCheck import MAX_PARTY_SIZE
from GUIDefines import GS_PARTYAI, OP_OR
from ie_stats import IE_CLASS

# the game's own party AI scripts (character record -> Behaviour), by IE_CLASS
ClassAIScripts = {
	1: "+fgtr_a",  # barbarian
	2: "+bardsng", # bard
	3: "+clerc_p", # cleric
	4: "+druid_a", # druid
	5: "+fgtr_a",  # fighter
	6: "+fgtr_a",  # monk
	7: "+fgtr_a",  # paladin
	8: "+rng_1",   # ranger
	9: "+thief_s", # rogue
	10: "+cmbtcst", # sorcerer
	11: "+cmbtcst", # wizard
}

def EnterGame():
	GemRB.GameSetPartySize(MAX_PARTY_SIZE)
	GemRB.GameSetProtagonistMode(2)

	GUICommon.SetSaveDir ()

	MessageWindow.OnLoad()
	AssignClassAI()

# once per campaign (the flag is saved), so a behaviour picked by the player later is kept
def AssignClassAI():
	if GemRB.GetGameVar ("GEMRB_CLASS_AI"):
		return
	for slot in range(1, GemRB.GetPartySize () + 1):
		GemRB.SetPlayerScript (slot, ClassAIScripts.get (GemRB.GetPlayerStat (slot, IE_CLASS), "+fgtr_a"))
	GemRB.GameSetScreenFlags (GS_PARTYAI, OP_OR)
	GemRB.SetGlobal ("GEMRB_CLASS_AI", "GLOBAL", 1)

#upgrade savegame to next version
def GameExpansion():
	#the original savegames got 0, but the engine upgrades all saves to 3
	#this is a good place to perform one-time adjustments if needed
	GemRB.GameSetExpansion(3)
	return
