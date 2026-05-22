package com.leumitdb.commands;

public interface LeumitDbCommandHandler<P> {

    String commandId();

    Class<P> payloadType();

    LeumitDbCommandResultEnvelope handle(
            LeumitDbCommandContext context,
            LeumitDbCommandRequestEnvelope request,
            P payload);
}
