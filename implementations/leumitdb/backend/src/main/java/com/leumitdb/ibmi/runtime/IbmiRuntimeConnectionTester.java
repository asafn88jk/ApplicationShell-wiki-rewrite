package com.leumitdb.ibmi.runtime;

public interface IbmiRuntimeConnectionTester {

    default RuntimeConnectionCheckOutput check(IbmiRuntimeConnectionSpec spec) {
        test(spec);
        return RuntimeConnectionCheckOutput.success("jdbc:as400://" + spec.host() + ":" + spec.port() + "/" + spec.defaultSchema(), java.util.Map.of());
    }

    void test(IbmiRuntimeConnectionSpec spec);
}
