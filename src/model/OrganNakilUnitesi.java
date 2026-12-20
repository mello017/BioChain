package model;

public class OrganNakilUnitesi extends TasiyiciKapsul {
    private int sarsintiSeviyesi;

    public OrganNakilUnitesi(String kapsulKodu, String icerikAdi, double sicaklik, int sarsintiSeviyesi) {
        super(kapsulKodu, icerikAdi, sicaklik, 240); // Organ naklinde standart 240 dk (4 saat) süre

        if (sarsintiSeviyesi < 1 || sarsintiSeviyesi > 10) {
            throw new IllegalArgumentException("Sarsıntı seviyesi 1 ile 10 arasında olmalıdır!");
        }
        this.sarsintiSeviyesi = sarsintiSeviyesi;
        durumKontrolEt(2.0, 6.0);
    }

    @Override
    public void sureIlerlet(int gecenDakika) {
           if ("KARANTINA".equals(getDurum())) {
             return; //
        }

        int sureKaybi = gecenDakika;
        // sarsıntı 6 ve üzerindeyse biyolojik bozulma 2 kat hızlanır
        if (sarsintiSeviyesi >= 6) {
            sureKaybi += gecenDakika;
        }
        setKalanSureDk(getKalanSureDk() - sureKaybi);
        durumKontrolEt(2.0, 6.0);
    }

    public void sarsintiUygula(int yeniSeviye) {
        this.sarsintiSeviyesi = Math.min(10, yeniSeviye);
        if (this.sarsintiSeviyesi >= 7) {
            setSicaklik(getSicaklik() + 1.2); // Sarsıntı soğutma verimini düşürür
        }
        durumKontrolEt(2.0, 6.0);
    }

    @Override
    public String getTurAdi() {
        return "Organ Nakil";
    }

    @Override
    public String getOzelBilgi() {
        return "Sarsıntı: " + sarsintiSeviyesi + "/10";
    }
}