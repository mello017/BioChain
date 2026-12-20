package model;


public class UltraSogukAsiKapsulu extends TasiyiciKapsul {
    private int kapakAcilmaSayisi;
    private int maxKapakLimiti;

    public UltraSogukAsiKapsulu(String kapsulKodu, String icerikAdi, double sicaklik, int maxKapakLimiti) {
        super(kapsulKodu, icerikAdi, sicaklik, 720); // Aşı kapsülü 720 dk dayanır

        if (maxKapakLimiti < 1 || maxKapakLimiti > 20) {
            throw new IllegalArgumentException("Kapak limiti 1 ile 20 arasında olmalıdır!");
        }
        this.kapakAcilmaSayisi = 0;
        this.maxKapakLimiti = maxKapakLimiti;
        durumKontrolEt(-80.0, -60.0);
    }

    @Override
    public void sureIlerlet(int gecenDakika) {
        if ("KARANTINA".equals(getDurum())) {
            return;
        }


        int sureKaybi = gecenDakika + (kapakAcilmaSayisi * 15);
        setKalanSureDk(getKalanSureDk() - sureKaybi);
        durumKontrolEt(-80.0, -60.0);
    }


    public void kapakAc() {
        kapakAcilmaSayisi++;
        setSicaklik(getSicaklik() + 4.5); // Kapak açılınca iç sıcaklık 4.5 derece artar

        if (kapakAcilmaSayisi > maxKapakLimiti) {
            setKalanSureDk(0); // Limit aşılırsa aşı bozulur
        }
        durumKontrolEt(-80.0, -60.0);
    }

    @Override
    public String getTurAdi() {
        return "Ultra Soğuk Aşı";
    }

    @Override
    public String getOzelBilgi() {
        return "Kapak: " + kapakAcilmaSayisi + "/" + maxKapakLimiti;
    }
}