package servis;

import model.OrganNakilUnitesi;
import model.TasiyiciKapsul;
import model.UltraSogukAsiKapsulu;
import java.util.ArrayList;


public class TelemetriYoneticisi {
    private ArrayList<TasiyiciKapsul> kapsulListesi;

    public TelemetriYoneticisi() {
        kapsulListesi = new ArrayList<>();
        ornekVerileriYukle();
    }

    // program açıldığında tablo boş görünmesin diye hazır örnek kayıtlar
    private void ornekVerileriYukle() {
        kapsulListesi.add(new OrganNakilUnitesi("ORG-101", "Kalp Grefti (Ankara -> İst)", 4.0, 2));
        kapsulListesi.add(new OrganNakilUnitesi("ORG-102", "Böbrek Nakil Ünitesi", 5.2, 6));
        kapsulListesi.add(new UltraSogukAsiKapsulu("ASI-201", "mRNA Biyolojik Aşı Seti", -72.0, 3));
        kapsulListesi.add(new UltraSogukAsiKapsulu("ASI-202", "Kök Hücre Numunesi", -63.5, 2));
    }

    public void kapsulEkle(TasiyiciKapsul yeniKapsul) {
        for (int i = 0; i < kapsulListesi.size(); i++) {
            if (kapsulListesi.get(i).getKapsulKodu().equalsIgnoreCase(yeniKapsul.getKapsulKodu())) {
                throw new IllegalArgumentException("Bu kapsül kodu zaten kayıtlı: " + yeniKapsul.getKapsulKodu());
            }
        }
        kapsulListesi.add(yeniKapsul);
    }

    // filtreleme varken satır numarası değişebileceği için kapsül koduna göre siliyoruz
    public void kapsulSil(String kapsulKodu) {
        for (int i = 0; i < kapsulListesi.size(); i++) {
            if (kapsulListesi.get(i).getKapsulKodu().equals(kapsulKodu)) {
                kapsulListesi.remove(i);
                break;
            }
        }
    }

    public void zamaniIlerlet(int dakika) {
        for (TasiyiciKapsul kapsul : kapsulListesi) {
            kapsul.sureIlerlet(dakika);
        }
    }

    public void anomaliTestiUygula(String kapsulKodu) {
        for (TasiyiciKapsul k : kapsulListesi) {
            if (k.getKapsulKodu().equals(kapsulKodu)) {
                if (k instanceof OrganNakilUnitesi) {
                    ((OrganNakilUnitesi) k).sarsintiUygula(8);
                } else if (k instanceof UltraSogukAsiKapsulu) {
                    ((UltraSogukAsiKapsulu) k).kapakAc();
                }
                break;
            }
        }
    }


    public ArrayList<TasiyiciKapsul> filtreliListeyiGetir(String turSecimi, String aramaMetni) {
        ArrayList<TasiyiciKapsul> sonucListesi = new ArrayList<>();
        String aranan = aramaMetni.trim().toLowerCase();

        for (TasiyiciKapsul k : kapsulListesi) {
            // 1. Adım: Açılır sekmedeki türe uyuyor mu?
            boolean turUygun = false;
            if ("Tümü".equals(turSecimi)) {
                turUygun = true;
            } else if ("Sadece Organ Nakil".equals(turSecimi) && k instanceof OrganNakilUnitesi) {
                turUygun = true;
            } else if ("Sadece Ultra Soğuk Aşı".equals(turSecimi) && k instanceof UltraSogukAsiKapsulu) {
                turUygun = true;
            }

            // arama kutusuna yazılan kelime kod geçiyor mu
            boolean aramaUygun = aranan.isEmpty()
                    || k.getKapsulKodu().toLowerCase().contains(aranan)
                    || k.getIcerikAdi().toLowerCase().contains(aranan);

            if (turUygun && aramaUygun) {
                sonucListesi.add(k);
            }
        }
        return sonucListesi;
    }

    public int durumSayisiGetir(String durumAdi) {
        int sayac = 0;
        for (TasiyiciKapsul k : kapsulListesi) {
            if (k.getDurum().equals(durumAdi)) {
                sayac++;
            }
        }
        return sayac;
    }

    public ArrayList<TasiyiciKapsul> getKapsulListesi() {
        return kapsulListesi;
    }
}