package top.qiguaideaaaa.ivpnconnector.config;

import top.qiguaideaaaa.ivpnconnector.ConfigManager;

public class ConfigEnum {
    public final String KEY;
    public final Object DEFAULT_VALUE;
    public final Class<?> CLASS;
    public final String COMMIT;
    public ConfigEnum(String key,Object defaultValue,Class<?> classType,boolean directlyRegister){
        this(key,defaultValue,classType,null,directlyRegister);
    }
    public ConfigEnum(String key,ConfigNode father,Object defaultValue,Class<?> classType,boolean directlyRegister){
        this(father.getChild(key),defaultValue,classType,null,directlyRegister);
    }
    public ConfigEnum(String key,ConfigNode father,Object defaultValue,Class<?> classType){
        this(father.getChild(key),defaultValue,classType,null,true);
    }
    public ConfigEnum(String key,Object defaultValue,Class<?> classType,String commit,boolean directlyRegister){
        this.KEY = key;
        this.DEFAULT_VALUE = defaultValue;
        this.CLASS = classType;
        this.COMMIT = commit;
        if(directlyRegister) this.register();
    }
    public ConfigEnum(String key,Object defaultValue,Class<?> classType,String commit){
        this(key,defaultValue,classType,commit,true);
    }
    public ConfigEnum(String key,ConfigNode father,Object defaultValue,Class<?> classType,String commit,boolean directlyRegister){
        this(father.getChild(key),defaultValue,classType,commit,directlyRegister);
    }
    public ConfigEnum(String key,ConfigNode father,Object defaultValue,Class<?> classType,String commit){
        this(father.getChild(key),defaultValue,classType,commit,true);
    }
    @SuppressWarnings("unchecked")
    public <T> T getDefault(){
        return (T) DEFAULT_VALUE;
    }
    private void register(){
        ConfigManager.registerConfigEnum(this);
    }
}
