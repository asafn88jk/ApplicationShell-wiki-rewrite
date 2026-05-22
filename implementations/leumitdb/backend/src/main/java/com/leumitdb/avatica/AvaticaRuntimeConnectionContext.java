package com.leumitdb.avatica;

import com.leumitdb.calcite.model.CompiledVirtualDatabase;
import com.leumitdb.ibmi.profile.IbmiConnectionProfile;

public record AvaticaRuntimeConnectionContext(
        AvaticaUser user,
        CompiledVirtualDatabase compiledModel,
        IbmiConnectionProfile profile,
        String ibmiPassword) {}
