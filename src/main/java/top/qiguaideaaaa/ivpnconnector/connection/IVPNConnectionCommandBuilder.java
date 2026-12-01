package top.qiguaideaaaa.ivpnconnector.connection;

import top.qiguaideaaaa.ivpnconnector.server.ServerEntry;

public class IVPNConnectionCommandBuilder {
    private String ivpnLocation = "ivpn";
    private ServerEntry serverHost  = new ServerEntry("us",443);
    private IVPNConnectionTask.Protocol protocol = ConnectionTask.Protocol.WIREGUARD_UDP;
    private int port = 443;
    private boolean enableIPV6 = true;
    private boolean enableV2ray = false;
    private boolean fwOff = false;
    private String v2rayType = "quic";
    private String customDNS = null;
    private int mtu = -1;
    public IVPNConnectionCommandBuilder setServerHost(ServerEntry host){
        this.serverHost = host;
        if(serverHost.isPortFixed()) this.port = serverHost.port;
        return this;
    }
    public IVPNConnectionCommandBuilder setProtocol(IVPNConnectionTask.Protocol protocol){
        this.protocol = protocol;
        return this;
    }
    public IVPNConnectionCommandBuilder setPort(int port){
        if(serverHost.isPortFixed()) return this;
        this.port = port;
        return this;
    }
    public IVPNConnectionCommandBuilder enableIPV6(boolean enableIPV6){
        this.enableIPV6 = enableIPV6;
        return this;
    }
    public IVPNConnectionCommandBuilder enableV2ray(boolean enableV2ray){
        this.enableV2ray = enableV2ray;
        return this;
    }
    public IVPNConnectionCommandBuilder setV2rayType(String v2rayType){
        this.v2rayType = v2rayType;
        return this;
    }
    public IVPNConnectionCommandBuilder firewallOff(boolean fwOff){
        this.fwOff = fwOff;
        return this;
    }
    public IVPNConnectionCommandBuilder setCustomDNS(String customDNS){
        this.customDNS = customDNS;
        return this;
    }
    public IVPNConnectionCommandBuilder setCustomMTU(int mtu){
        this.mtu = mtu;
        return this;
    }
    public IVPNConnectionCommandBuilder setIVPNLocation(String ivpnLocation) {
        this.ivpnLocation = ivpnLocation;
        return this;
    }

    public String get(){
        StringBuilder builder = new StringBuilder(this.ivpnLocation)
                .append(" ")
                .append("connect ")
                .append("-p ")
                .append(protocol.lowerCaseName)
                .append(" ");
        if(enableIPV6) builder.append("-ipv6tunnel ");
        if(enableV2ray) builder.append("-v2ray ").append(v2rayType).append(" ");
        if(fwOff) builder.append("-fw_off ");
        if(customDNS != null) builder.append("-dns ").append(customDNS).append(" ");
        if(mtu>0) builder.append("-mtu ").append(mtu).append(" ");
        builder.append("-port ")
                .append(protocol.portProtocol)
                .append(":")
                .append(port)
                .append(" ");
        builder.append("-l ")
                .append(serverHost.serverAddress);
        return builder.toString();
    }
}
