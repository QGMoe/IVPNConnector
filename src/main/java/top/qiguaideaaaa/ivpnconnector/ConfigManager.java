package top.qiguaideaaaa.ivpnconnector;
import org.simpleyaml.configuration.comments.CommentType;
import org.simpleyaml.configuration.file.YamlFile;
import top.qiguaideaaaa.ivpnconnector.config.ConfigEnum;
import top.qiguaideaaaa.ivpnconnector.config.ConnectionConfigEnum;
import top.qiguaideaaaa.ivpnconnector.config.DeprecatedConfigEnum;
import top.qiguaideaaaa.ivpnconnector.config.ProgramConfigEnum;
import top.qiguaideaaaa.ivpnconnector.connection.ConnectionTask;
import top.qiguaideaaaa.ivpnconnector.connection.IVPNConnectionTask;
import top.qiguaideaaaa.log.LogLevel;
import top.qiguaideaaaa.log.logger.Logger;
import top.qiguaideaaaa.log.factory.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class ConfigManager {
    public static final Logger logger = LoggerFactory.getLogger(ConfigManager.class);
    private static YamlFile configuration;
    public static final String CONFIG_FILE_NAME = "config.yaml";
    public static final File CONFIG_FILE = new File(CONFIG_FILE_NAME);
    public static final List<ConfigEnum> configEnums = new ArrayList<>();
    private ConfigManager(){}
    public static void initialiseConfigEnums(){
        ConnectionConfigEnum.DEFAULT_PORT.getDefault();
        ProgramConfigEnum.LOGGER_LEVEL.getDefault();
    }
    public static void initialise() throws IOException {
        initialiseConfigEnums();
        if(configuration != null) return;
        logger.info("Loading config file from %s",CONFIG_FILE.getAbsolutePath());
        if(!CONFIG_FILE.exists()) CONFIG_FILE.createNewFile();
        configuration = new YamlFile(CONFIG_FILE);
        configuration.load();
        buildConfig();
        DeprecatedConfigEnum.transferOldConfigs();
    }
    private static void buildConfig(){
        for(ConfigEnum config:configEnums){
            Object object = configuration.get(config.KEY);
            if(object == null) setToDefault(config);
            else configuration.setComment(config.KEY,config.COMMIT,CommentType.BLOCK);
        }
    }
    public static void transferConfig(ConfigEnum oldConfigEnum,ConfigEnum newConfigEnum){
        if(!newConfigEnum.CLASS.isAssignableFrom(oldConfigEnum.CLASS)) throw new IllegalArgumentException();
        if(!containConfig(oldConfigEnum)) return;
        set(newConfigEnum,getConfig(oldConfigEnum));
        delete(oldConfigEnum);
        logger.info("Transferred old configuration %s to new configuration %s",oldConfigEnum.KEY,newConfigEnum.KEY);
    }
    /*
     * Getter
     */
    public static boolean containConfig(ConfigEnum configEnum){
        return configuration.contains(configEnum.KEY);
    }
    public static List<String> getHosts(){
        return configuration.getStringList(ConnectionConfigEnum.HOST.KEY);
    }
    public static IVPNConnectionTask.Protocol getProtocol(){
        final String protocolName = configuration.getString(ConnectionConfigEnum.VPN_PROTOCOL.KEY,ConnectionConfigEnum.VPN_PROTOCOL.getDefault());
        final String protocolIP = configuration.getString(ConnectionConfigEnum.IP_PROTOCOL.KEY,ConnectionConfigEnum.IP_PROTOCOL.getDefault());
        switch (protocolName){
            case "WireGuard"->{return ConnectionTask.Protocol.WIREGUARD_UDP;}
            case "OpenVPN"->{
                switch (protocolIP){
                    case "TCP"->{return ConnectionTask.Protocol.OPENVPN_TCP;}
                    case "UDP"->{return ConnectionTask.Protocol.OPENVPN_UDP;}
                    default -> {
                        setToDefault(ConnectionConfigEnum.IP_PROTOCOL);
                        return ConnectionTask.Protocol.OPENVPN_UDP;}
                }
            }
            default -> {
                setToDefault(ConnectionConfigEnum.VPN_PROTOCOL);
                setToDefault(ConnectionConfigEnum.IP_PROTOCOL);
                return ConnectionTask.Protocol.WIREGUARD_UDP;
            }
        }
    }
    public static LogLevel getLogLevel(){
        String levelName = configuration.getString(ProgramConfigEnum.LOGGER_LEVEL.KEY,ProgramConfigEnum.LOGGER_LEVEL.getDefault());
        for(LogLevel level:LogLevel.values()) if(level.name().equals(levelName)) return level;
        setToDefault(ProgramConfigEnum.LOGGER_LEVEL);
        return LogLevel.INFO;
    }
    public static Object getConfig(ConfigEnum configEnum){
        return configuration.get(configEnum.KEY,configEnum.DEFAULT_VALUE);
    }
    public static boolean getBooleanConfig(ConfigEnum configEnum){
        if(configEnum.CLASS != Boolean.class) throw new IllegalArgumentException();
        return configuration.getBoolean(configEnum.KEY,configEnum.getDefault());
    }
    public static int getIntegerConfig(ConfigEnum configEnum){
        if(configEnum.CLASS != Integer.class) throw new IllegalArgumentException();
        return configuration.getInt(configEnum.KEY,configEnum.getDefault());
    }
    public static String getStringConfig(ConfigEnum configEnum){
        if(configEnum.CLASS != String.class) throw new IllegalArgumentException();
        return configuration.getString(configEnum.KEY,configEnum.getDefault());
    }
    public static List<Integer> getSecondaryPorts(){
        return configuration.getIntegerList(ConnectionConfigEnum.SECONDARY_PORTS.KEY);
    }
    /*
     * Saving
     */
    public static void setDefaultPort(int newDefaultPort){
        if(newDefaultPort <1 || newDefaultPort>65535) return;
        set(ConnectionConfigEnum.DEFAULT_PORT,newDefaultPort);
    }
    public static void delete(ConfigEnum configEnum){
        if(configEnum == null) return;
        configuration.remove(configEnum.KEY);
    }
    public static void saveConfig(){
        try {
            configuration.save();
        } catch (IOException e) {
            logger.warn("Couldn't save config file",e);
        }
    }
    private static void setToDefault(ConfigEnum config){
        logger.info("Reset Config %s to default:%s",config.KEY,config.DEFAULT_VALUE.toString());
        configuration.set(config.KEY,config.DEFAULT_VALUE);
        if(config.COMMIT != null) configuration.setComment(config.KEY,config.COMMIT, CommentType.BLOCK);
    }
    private static void set(ConfigEnum config,Object value){
        if(!config.CLASS.isAssignableFrom(value.getClass()))
            throw new IllegalArgumentException("Couldn't set a "+value.getClass().descriptorString()+" value to "+config.CLASS.descriptorString()+" config.");
        configuration.set(config.KEY,value);
        if(config.COMMIT != null) configuration.setComment(config.KEY,config.COMMIT, CommentType.BLOCK);
    }
    /*
     * Registration
     */
    public static void registerConfigEnum(ConfigEnum newConfig){
        if(newConfig == null) return;
        configEnums.add(newConfig);
    }
}
