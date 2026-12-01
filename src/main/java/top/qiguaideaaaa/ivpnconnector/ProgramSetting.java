package top.qiguaideaaaa.ivpnconnector;

import top.qiguaideaaaa.ivpnconnector.config.ConnectionConfigEnum;
import top.qiguaideaaaa.ivpnconnector.config.ProgramConfigEnum;
import top.qiguaideaaaa.ivpnconnector.connection.ConnectionTask;
import top.qiguaideaaaa.ivpnconnector.connection.IVPNConnectionTask;
import top.qiguaideaaaa.ivpnconnector.server.ServerEntry;
import top.qiguaideaaaa.base.network.IPTools;
import top.qiguaideaaaa.log.LogLevel;
import top.qiguaideaaaa.log.logger.Logger;

import java.util.ArrayList;
import java.util.List;

public class ProgramSetting {
    public static final String OPENVPN_SUFFIX = ".gw.ivpn.net";
    public static final String WIREGUARD_SUFFIX = ".wg.ivpn.net";
    private static final Logger logger = SystemLogManager.getLogger("Settings");
    /*
     * Connection Setting
     */
    private List<ServerEntry> serverEntries;
    private List<Integer> secondaryPorts = new ArrayList<>();
    private IVPNConnectionTask.Protocol primaryProtocol = ConnectionTask.Protocol.WIREGUARD_UDP;
    private int primaryPort = 443;
    private int waitingConnectingTime = 60000;
    private int customMTU = -1;
    private boolean enableIPv6 = false;
    private boolean enableObfsproxy = false;
    private boolean enableV2ray = false;
    private boolean automaticallySaveConnectablePort = false;
    private boolean doNotEnableFirewall = false;
    private String obfuscatedProxyType = "obfs4";
    private String v2rayType = "quic";
    private String customDNS = null;
    // Manual WireGuard Setting
    private boolean enableManualWireGuardConnector = ConnectionConfigEnum.ENABLE_MANUAL_WIREGUARD_CONNECTOR.getDefault();
    private String wireguardPrivateKey = "",wireguardIPAddress = "";
    /*
     * Program Setting
     */
    private LogLevel recordLogLevel = LogLevel.INFO;
    private int connectionCheckPeriod =  ProgramConfigEnum.CONNECTION_CHECK_PERIOD.getDefault();
    private String serverUsedToBeCheckedConnection = ProgramConfigEnum.SERVER_USED_TO_BE_CHECKED.getDefault();
    private int reconnectionTrigger = ProgramConfigEnum.RECONNECTION_TRIGGER.getDefault();
    private String ivpnCilLocation = "ivpn";
    /*
     * Construct
     */
    private void init(){
        /*
         * Read Program Basic Settings
         */
        recordLogLevel = ConfigManager.getLogLevel();
        ivpnCilLocation = ConfigManager.getStringConfig(ProgramConfigEnum.IVPN_INSTALLED_LOCATION);
        connectionCheckPeriod = ConfigManager.getIntegerConfig(ProgramConfigEnum.CONNECTION_CHECK_PERIOD);
        reconnectionTrigger = ConfigManager.getIntegerConfig(ProgramConfigEnum.RECONNECTION_TRIGGER);
        serverUsedToBeCheckedConnection = ConfigManager.getStringConfig(ProgramConfigEnum.SERVER_USED_TO_BE_CHECKED);
        /*
         * Read Server Information
         */
        primaryProtocol = ConfigManager.getProtocol();
        String hostSuffix = WIREGUARD_SUFFIX;
        switch (primaryProtocol){
            case OPENVPN_TCP,OPENVPN_UDP -> hostSuffix = OPENVPN_SUFFIX;
            case WIREGUARD_UDP -> hostSuffix = WIREGUARD_SUFFIX;
        }
        List<String> serverHosts = ConfigManager.getHosts();
        serverEntries = new ArrayList<>();
        for(int i=0;i<serverHosts.size();i++){
            String[] entry = serverHosts.get(i).split(":");
            int port = -1;
            if(entry.length>1) port = Integer.parseInt(entry[1]);
            serverHosts.set(i,entry[0]+hostSuffix);
            serverEntries.add(new ServerEntry(serverHosts.get(i),port));
            logger.debug("Set server host [%d] : %s",i,serverEntries.get(serverEntries.size()-1).toString());
        }
        /*
         * Read Connection Settings
         */
        primaryPort = ConfigManager.getIntegerConfig(ConnectionConfigEnum.DEFAULT_PORT);
        automaticallySaveConnectablePort = ConfigManager.getBooleanConfig(ConnectionConfigEnum.AUTOMATIC_CHANGE_PORT);
        enableIPv6 = ConfigManager.getBooleanConfig(ConnectionConfigEnum.ENABLE_IPV6);
        enableV2ray = ConfigManager.getBooleanConfig(ConnectionConfigEnum.ENABLE_V2RAY);
        doNotEnableFirewall = ConfigManager.getBooleanConfig(ConnectionConfigEnum.NOT_ENABLE_FIREWALL);
        customDNS = ConfigManager.getStringConfig(ConnectionConfigEnum.CUSTOM_DNS);
        customMTU = ConfigManager.getIntegerConfig(ConnectionConfigEnum.CUSTOM_MTU);
        waitingConnectingTime = ConfigManager.getIntegerConfig(ConnectionConfigEnum.CONNECTING_WAIT_TIME);
        if(!isValidPort(primaryPort)){
            logger.warn("%d is not a valid port, switch to default port %d",primaryPort, ConnectionConfigEnum.DEFAULT_PORT.DEFAULT_VALUE);
            primaryPort = ConnectionConfigEnum.DEFAULT_PORT.getDefault();
        }
        List<Integer> ports = ConfigManager.getSecondaryPorts();
        for (int port : ports) {
            if (!isValidPort(port)) logger.warn("secondary port %d is not a valid port", port);
            else secondaryPorts.add(port);
        }
        if(!IPTools.isValidIPv4(customDNS) && !IPTools.isValidIPv6(customDNS)){
            logger.info("Custom DNS Disabled.");
            customDNS = null;
        }
        if(customMTU>0 && (customMTU < 1300 ||customMTU>8896)){
            logger.warn("MTU %d is not a valid MTU value, it should be in [%d,%d]",customMTU,1300,8896);
        }
        // Read Manual WireGuard Setting
        enableManualWireGuardConnector = ConfigManager.getBooleanConfig(ConnectionConfigEnum.ENABLE_MANUAL_WIREGUARD_CONNECTOR);
        wireguardPrivateKey = ConfigManager.getStringConfig(ConnectionConfigEnum.WIREGUARD_PRIVATE_KEY);
        wireguardIPAddress = ConfigManager.getStringConfig(ConnectionConfigEnum.WIREGUARD_IP_ADDRESS);
    }
    public ProgramSetting(){this.init();}
    /*
     * Getter
     */
    public LogLevel getRecordLogLevel() {
        return recordLogLevel;
    }
    public int getConnectionCheckPeriod() {
        return connectionCheckPeriod;
    }

    public String getServerUsedToBeCheckedConnection() {
        return serverUsedToBeCheckedConnection;
    }

    public int getPrimaryPort() {
        return primaryPort;
    }
    public int getWaitingConnectingTime() {
        return waitingConnectingTime;
    }
    public List<Integer> getSecondaryPorts() {
        return secondaryPorts;
    }
    public IVPNConnectionTask.Protocol getPrimaryProtocol() {
        return primaryProtocol;
    }
    public List<ServerEntry> getServerEntries() {
        return serverEntries;
    }

    public boolean isEnableIPv6(){
        return this.enableIPv6;
    }
    public boolean isEnableV2ray(){
        return this.enableV2ray;
    }
    public String getV2rayType(){
        return this.v2rayType;
    }
    public String getCustomDNS() {
        return customDNS;
    }
    public int getCustomMTU(){return customMTU;};
    public boolean isNotEnableFirewall() {
        return doNotEnableFirewall;
    }
    public String getIvpnCilLocation() {
        return ivpnCilLocation;
    }
    public int getReconnectionTrigger(){ return reconnectionTrigger;}
    // Getter For Wireguard

    public boolean isEnableManualWireGuardConnector() {
        return enableManualWireGuardConnector;
    }

    public String getWireguardIPAddress() {
        return wireguardIPAddress;
    }

    public String getWireguardPrivateKey() {
        return wireguardPrivateKey;
    }

    /*
     * Setter
     */
    public void setPrimaryPort(int primaryPort) {
        if(!automaticallySaveConnectablePort) return;
        if(!isValidPort(primaryPort) ) return;
        this.primaryPort = primaryPort;
        ConfigManager.setDefaultPort(primaryPort);
        ConfigManager.saveConfig();
    }
    /*
     * Static
     */
    public static final int[] fixedPorts = {53,80,123,443,500,1194,2049,2050,4500,30587,41893,48574,58237};
    public static boolean isValidPort(int port){
        for(int p:fixedPorts){
            if(p == port) return true;
        }
        if(port>=5500 && port<20000) return true;
        if(port>=30000 && port<=65000) return true;
        return false;
    }
}
