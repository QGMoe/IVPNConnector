package top.qiguaideaaaa.ivpnconnector.config;

import top.qiguaideaaaa.ivpnconnector.connection.ConnectionTask;

import java.util.ArrayList;
import java.util.Collections;
public final class ConnectionConfigEnum {
    public final static ConfigEnum HOST = new ConfigEnum("Host",ConfigNode.CONNECTION, new ArrayList<>(Collections.singleton("us-ca3")),ArrayList.class,
            "Servers that IVPN Connector will connect to. Add multiple servers will let IVPN Connector randomly connect to one of them.");
    public final static ConfigEnum DEFAULT_PORT = new ConfigEnum("Default Port",ConfigNode.CONNECTION,443,Integer.class);
    public final static ConfigEnum SECONDARY_PORTS = new ConfigEnum("Secondary Port",ConfigNode.CONNECTION,new ArrayList<Integer>(),ArrayList.class);
    public final static ConfigEnum VPN_PROTOCOL = new ConfigEnum("VPN Protocol",ConfigNode.CONNECTION, ConnectionTask.Protocol.WIREGUARD_UDP.lowerCaseName, String.class);
    public final static ConfigEnum IP_PROTOCOL = new ConfigEnum("IP Protocol",ConfigNode.CONNECTION,"UDP",String.class);
    public final static ConfigEnum ENABLE_IPV6 = new ConfigEnum("Enable IPv6",ConfigNode.CONNECTION,true,Boolean.class,"Enable IPv6 Support for VPN Connection, Only available for WireGuard.");
    public final static ConfigEnum NOT_ENABLE_FIREWALL = new ConfigEnum("Don't enable firewall",ConfigNode.CONNECTION,false,Boolean.class,"If the firewall is currently off, do not turn on it when connecting");
    public final static ConfigEnum AUTOMATIC_CHANGE_PORT = new ConfigEnum("Automatically_Change_Port",ConfigNode.CONNECTION,false,Boolean.class,"If default port can't be connected, program will change it to the connectable port automatically.");
    public final static ConfigEnum CONNECTING_WAIT_TIME = new ConfigEnum("Connecting_Wait_Time",ConfigNode.CONNECTION,60000,Integer.class,"How long should program wait the connecting.Set it to a negative value to disable it.");
    public final static ConfigEnum ENABLE_V2RAY = new ConfigEnum("Enable V2ray",ConfigNode.CONNECTION_V2RAY,false,Boolean.class,"Use v2ray obfuscation. Currently only Quic is available for wireguard.");
    public final static ConfigEnum CUSTOM_DNS = new ConfigEnum("Custom DNS",ConfigNode.CONNECTION_ADVANCED,"Default",String.class,"Set custom dns for vpn connection, set it to an invalid value to use default dns setting.");
    public final static ConfigEnum CUSTOM_MTU = new ConfigEnum("MTU",ConfigNode.CONNECTION_ADVANCED,-1,Integer.class,"Set MTU for vpn connection,set it to a negative value to use default mtu, ranging between 1300 and 8896 (bytes).");
    public final static ConfigEnum ENABLE_MANUAL_WIREGUARD_CONNECTOR = new ConfigEnum("Enable Manual WireGuard Connector",ConfigNode.CONNECTION_MANUAL_WIREGUARD,false,Boolean.class,"Let IVPN Connector to use manual wireguard connection instead of IVPN Client.");
    public final static ConfigEnum WIREGUARD_PRIVATE_KEY = new ConfigEnum("WireGuard Private Key",ConfigNode.CONNECTION_MANUAL_WIREGUARD,"",String.class);
    public final static ConfigEnum WIREGUARD_IP_ADDRESS = new ConfigEnum("WireGuard IP Address",ConfigNode.CONNECTION_MANUAL_WIREGUARD,"",String.class,"The content of Address in the Interface section.");
    private ConnectionConfigEnum(){}
}
