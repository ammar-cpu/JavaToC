// Merenje: cisto racunanje, bez objekata.
// Prosti brojevi deljenjem, rekurzivni Fibonaci (mnogo poziva), linearni kongruentni
// generator sa prelamanjem int-a i zbir reda sa double-ovima.
class Racunanje {
    public static void main(String[] args) {
        System.out.println("prostih do 3000000: " + brojProstih(3000000));
        System.out.println("fib(37) = " + fib(37));
        System.out.println("lcg: " + lcg(300000000));
        System.out.println("zbir 1/k^2: " + zbirReda(200000000));
    }

    static int brojProstih(int n) {
        int broj = 0;
        for (int i = 2; i <= n; i++) {
            boolean prost = true;
            for (int d = 2; d * d <= i; d++) {
                if (i % d == 0) {
                    prost = false;
                    break;
                }
            }
            if (prost) broj++;
        }
        return broj;
    }

    static int fib(int n) {
        if (n < 2) return n;
        return fib(n - 1) + fib(n - 2);
    }

    // x = x * a + c, sa prelamanjem kao u Javi (u C-u preko -fwrapv)
    static int lcg(int koraka) {
        int x = 12345;
        int kontrola = 0;
        for (int i = 0; i < koraka; i++) {
            x = x * 1103515245 + 12345;
            int ostatak = x % 1000;
            if (ostatak < 0) {
                ostatak += 1000;
            }
            kontrola += ostatak;
        }
        return kontrola;
    }

    static double zbirReda(int n) {
        double s = 0;
        for (int k = 1; k <= n; k++) {
            s += 1.0 / ((double) k * k);
        }
        return s;
    }
}