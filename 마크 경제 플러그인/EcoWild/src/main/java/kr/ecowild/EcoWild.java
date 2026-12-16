package kr.ecowild;

import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.time.ZoneId;
import java.util.logging.Level;

public final class EcoWild extends JavaPlugin {
    public Db db;
    public Econ econ;
    public Notes notes;
    public Mail mail;
    public ShopManager shop;
    public AuctionManager auction;
    public LandManager land;
    private FileConfiguration landCfg;

    private static final String[] COMMANDS = {"money", "moneyof", "pay", "givemoney", "takemoney", "baltop", "note", "shop", "shopadmin",
        "ah", "ahsell", "ahadmin", "land", "landadmin", "noteadmin", "ecoadmin", "claimmail"};

    public FileConfiguration landCfg() { return landCfg; }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        if (!new File(getDataFolder(), "shop.yml").exists()) saveResource("shop.yml", false);
        if (!new File(getDataFolder(), "land.yml").exists()) saveResource("land.yml", false);
        try {
            db = new Db(new File(getDataFolder(), "economy.db"));
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "데이터베이스 초기화 실패 - 플러그인을 비활성화합니다.", e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        econ = new Econ(this);
        notes = new Notes(this);
        mail = new Mail(this);
        shop = new ShopManager(this);
        auction = new AuctionManager(this);
        land = new LandManager(this);
        loadConfigs();

        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getServer().getPluginManager().registerEvents(new CoreListener(this), this);
        getServer().getPluginManager().registerEvents(new LandListener(this), this);

        Commands cmds = new Commands(this);
        for (String n : COMMANDS) {
            PluginCommand pc = getCommand(n);
            if (pc == null) { getLogger().warning("명령어 등록 실패: " + n); continue; }
            pc.setExecutor(cmds);
            pc.setTabCompleter(cmds);
        }
        for (Player p : Bukkit.getOnlinePlayers()) econ.ensure(p);   // /reload 대비
        getLogger().info("EcoWild 활성화 완료");
    }

    private void loadConfigs() {
        reloadConfig();
        try { Txt.ZONE = ZoneId.of(getConfig().getString("timezone", "Asia/Seoul")); }
        catch (Exception e) { getLogger().warning("timezone 값이 올바르지 않아 Asia/Seoul 사용"); }
        landCfg = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "land.yml"));
        shop.load();
        land.load();
    }

    /** 설정 다시 불러오기 (열려 있는 GUI는 모두 닫는다) */
    public void reloadAll() {
        closeGuis();
        loadConfigs();
    }

    private void closeGuis() {
        for (Player p : Bukkit.getOnlinePlayers())
            if (p.getOpenInventory().getTopInventory().getHolder(false) instanceof Gui) p.closeInventory();
    }

    @Override
    public void onDisable() {
        closeGuis();
        if (land != null) land.stopTasks();
        if (db != null) db.close();
    }
}
