package top.qiguaideaaaa.ivpnconnector.connection;

import java.util.List;

public interface ConnectionTask {
    void connect();
    int getConnectablePort();
    void setSecondaryPorts(List<Integer> secondaryPorts);
    static int getRandomPort(){
        return (int)(Math.random()*4500+5500);
    }

    enum Protocol {
        WIREGUARD_UDP("WireGuard", "UDP"),
        OPENVPN_UDP("OpenVPN", "UDP"),
        OPENVPN_TCP("OpenVPN","TCP");
        public final String lowerCaseName;
        public final String portProtocol;

        Protocol(String lowerCaseName, String portProtocol) {
            this.lowerCaseName = lowerCaseName;
            this.portProtocol = portProtocol;
        }
    }
}
