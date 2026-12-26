class Kontrola {
    public static void main(String[] args) {
        int n = 7;
        if (n % 2 == 0) {
            System.out.println("paran");
        } else {
            System.out.println("neparan");
        }

        if (n > 10) System.out.println("veliki");
        else if (n > 5) System.out.println("srednji");
        else System.out.println("mali");

        int i = 0;
        int suma = 0;
        while (i < 10) {
            suma += i;
            i++;
        }
        System.out.println(suma);

        for (int j = 0; j < 5; j++) {
            System.out.print(j);
            System.out.print(" ");
        }
        System.out.println();

        int k = 0;
        for (; k < 100; k++) {
            if (k == 3) continue;
            if (k == 6) break;
            System.out.print(k);
        }
        System.out.println();
        System.out.println(k);

        int red = 1;
        while (red <= 3) {
            int kol = 1;
            while (kol <= red) {
                System.out.print("*");
                kol++;
            }
            System.out.println();
            red++;
        }

        for (int a = 1; a <= 3; a++) {
            for (int b = 1; b <= 3; b++) {
                if (b == 2) continue;
                if (a == 3) break;
                System.out.println(a * 10 + b);
            }
        }

        int x = 0;
        while (true) {
            x += 7;
            if (x > 30) break;
        }
        System.out.println(x);

        int y = 5;
        if (y > 0 && 10 / y == 2) System.out.println("kratko spajanje radi");
        int z = 0;
        if (z != 0 && 10 / z == 1) System.out.println("ne sme");
        if (z == 0 || 10 / z == 1) System.out.println("ili isto");
    }
}