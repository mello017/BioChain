package model;

public abstract class TasiyiciKapsul {
    private String kapsulKodu;
    private String icerikAdi;
    private double sicaklik;
    private int kalanSureDk;
    private int baslangicSureDk;
    private String durum; // NORMAL, ACIL_ROTA, KARANTINA

    public TasiyiciKapsul(String kapsulKodu, String icerikAdi, double sicaklik, int baslangicSureDk) {
        if (kapsulKodu == null || kapsulKodu.trim().isEmpty()) {
            throw new IllegalArgumentException("Kapsül kodu boş bırakılamaz!");
        }
        if (icerikAdi == null || icerikAdi.trim().isEmpty()) {
            throw new IllegalArgumentException("İçerik adı boş bırakılamaz!");
        }
        setSicaklik(sicaklik);

        this.kapsulKodu = kapsulKodu.trim().toUpperCase();
        this.icerikAdi = icerikAdi.trim();
        this.baslangicSureDk = baslangicSureDk;
        this.kalanSureDk = baslangicSureDk;
        this.durum = "NORMAL";
    }

    public abstract void sureIlerlet(int gecenDakika);

    public abstract String getTurAdi();

    public abstract String getOzelBilgi();

    protected void durumKontrolEt(double minSicaklik, double maxSicaklik) {
        if (sicaklik < minSicaklik || sicaklik > maxSicaklik || kalanSureDk <= 0) {
            kalanSureDk = Math.max(0, kalanSureDk);
            durum = "KARANTINA";
        } else if (getCanlilikYuzdesi() <= 25) {
            durum = "ACIL_ROTA";
        } else {
            durum = "NORMAL";
        }
    }

    public int getCanlilikYuzdesi() {
        if (baslangicSureDk <= 0) return 0;
        int yuzde = (int) ((kalanSureDk * 100.0) / baslangicSureDk);
        return Math.max(0, Math.min(100, yuzde));
    }

    public String getKapsulKodu() {
        return kapsulKodu;
    }

    public String getIcerikAdi() {
        return icerikAdi;
    }

    public double getSicaklik() {
        return sicaklik;
    }

    public void setSicaklik(double sicaklik) {
        // fiziksel olarak imkansız sıcaklık kontrolü
        if (sicaklik < -273.15 || sicaklik > 100.0) {
            throw new IllegalArgumentException("Geçersiz sıcaklık değeri (-273 ile +100 arası olmalı)!");
        }
        this.sicaklik = sicaklik;
    }

    public int getKalanSureDk() {
        return kalanSureDk;
    }

    protected void setKalanSureDk(int kalanSureDk) {
        this.kalanSureDk = Math.max(0, kalanSureDk);
    }

    public String getDurum() {
        return durum;
    }
}