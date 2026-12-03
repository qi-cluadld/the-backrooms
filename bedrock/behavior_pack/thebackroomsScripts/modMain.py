# -*- coding: utf-8 -*-
"""The Backrooms - China Edition (ModSDK) entry point.

Python 2 syntax: MC Studio's ModSDK runtime is Python 2.7.
"""

from mod.common.mod import Mod
import mod.server.extraServerApi as serverApi
import mod.client.extraClientApi as clientApi


@Mod.Binding(name="thebackrooms", version="0.1.0")
class TheBackroomsMod(object):

    def __init__(self):
        print "===== The Backrooms (ModSDK) loaded ====="

    @Mod.InitServer()
    def init_server(self):
        serverApi.RegisterSystem(
            "thebackrooms", "BackroomsServer",
            "thebackroomsScripts.server.BackroomsServer.Main")

    @Mod.DestroyServer()
    def destroy_server(self):
        pass

    @Mod.InitClient()
    def init_client(self):
        clientApi.RegisterSystem(
            "thebackrooms", "BackroomsClient",
            "thebackroomsScripts.client.BackroomsClient.Main")

    @Mod.DestroyClient()
    def destroy_client(self):
        pass
