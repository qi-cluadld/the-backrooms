# -*- coding: utf-8 -*-
"""Client side placeholder.

The preview/HUD work (yellow edges before a noclip, sanity vignette) will live
here later; for the vertical slice it only reacts to the dimension message.
"""

import mod.client.extraClientApi as clientApi

ClientSystem = clientApi.GetClientSystemCls()


class Main(ClientSystem):

    def __init__(self, namespace, systemName):
        ClientSystem.__init__(self, namespace, systemName)
        print "===== The Backrooms client system up ====="

    def Destroy(self):
        print "===== The Backrooms client system down ====="
