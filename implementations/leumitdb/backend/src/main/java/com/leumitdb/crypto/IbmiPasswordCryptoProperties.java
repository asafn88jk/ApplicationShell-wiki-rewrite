package com.leumitdb.crypto;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "leumitdb.crypto.ibmi-password")
public class IbmiPasswordCryptoProperties {

    private String activeKeyId = "local-dev";
    private String activeKey;
    private Map<String, String> oldKeys = new LinkedHashMap<>();

    public String getActiveKeyId() {
        return activeKeyId;
    }

    public void setActiveKeyId(String activeKeyId) {
        this.activeKeyId = activeKeyId;
    }

    public String getActiveKey() {
        return activeKey;
    }

    public void setActiveKey(String activeKey) {
        this.activeKey = activeKey;
    }

    public Map<String, String> getOldKeys() {
        return oldKeys;
    }

    public void setOldKeys(Map<String, String> oldKeys) {
        this.oldKeys = oldKeys == null ? new LinkedHashMap<>() : new LinkedHashMap<>(oldKeys);
    }
}
