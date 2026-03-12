package org.quen.qnlevel.network.packet;

public class VerifyPacket {
    private String user;
    private String plugin;
    private String authorization;
    private String machine;

    public VerifyPacket(String user,String plugin,String authorization,String machine){
        this.user = user;
        this.plugin = plugin;
        this.authorization = authorization;
        this.machine = machine;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPlugin() {
        return plugin;
    }

    public void setPlugin(String plugin) {
        this.plugin = plugin;
    }

    public String getAuthorization() {
        return authorization;
    }

    public void setAuthorization(String authorization) {
        this.authorization = authorization;
    }

    public String getMachine() {
        return machine;
    }

    public void setMachine(String machine) {
        this.machine = machine;
    }
}
