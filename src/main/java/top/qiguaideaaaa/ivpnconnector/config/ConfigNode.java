package top.qiguaideaaaa.ivpnconnector.config;

public enum ConfigNode {
    PROGRAM("Program","Settings for Program"),
    PROGRAM_CHECKING("Connection Checking",PROGRAM,"Setting for how IVPN Connector checks VPN Connection"),
    CONNECTION("Connection","Setting for Connection"),
    CONNECTION_ADVANCED("Advanced",CONNECTION,null),
    CONNECTION_OBFSPROXY("Obfsproxy",CONNECTION,null),
    CONNECTION_V2RAY("V2ray",CONNECTION,null),
    CONNECTION_MANUAL_WIREGUARD("Manual WireGuard",CONNECTION,"Configuration for manual WireGuard connection.")
    ;
    public final String KEY;
    public final String COMMIT;
    ConfigNode(String key){
        this(key,null);
    }
    ConfigNode(String key,String commit){
        this.KEY = key;
        this.COMMIT = commit;
    }
    ConfigNode(String key,ConfigNode father,String commit){
        this(father.getChild(key),commit);
    }
    public String getChild(String childKey){
        return this.KEY+"."+childKey;
    }
}
