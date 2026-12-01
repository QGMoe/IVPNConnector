package top.qiguaideaaaa.ivpnconnector.config;

import top.qiguaideaaaa.ivpnconnector.ConfigManager;

import static top.qiguaideaaaa.ivpnconnector.ConfigManager.transferConfig;
public final class DeprecatedConfigEnum {
    public final static ConfigEnum CONNECTION_CHECK_PERIOD = new ConfigEnum("Check Period",ConfigNode.PROGRAM,60000,Integer.class,"How long should program check internet connection",false);
    public static void transferOldConfigs(){
        transferConfig(CONNECTION_CHECK_PERIOD,ProgramConfigEnum.CONNECTION_CHECK_PERIOD);
        ConfigManager.saveConfig();
    }
}
