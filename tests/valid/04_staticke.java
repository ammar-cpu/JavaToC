class Staticke {
    public static void main(String[] args) {
        System.out.println(faktorijel(10));
        System.out.println(fib(20));
        System.out.println(nzd(84, 36));
        System.out.println(stepen(2.0, 10));
        System.out.println(jeProst(97));
        System.out.println(jeProst(91));
        pozdrav(3);
        System.out.println(kvadrat(4) + kvadrat(3));
        System.out.println(prosek(1, 2));
        System.out.println(apsolutno(-5));
        System.out.println(znak(-2) + znak(0) + znak(9));
        System.out.println(Pomocna.dupliraj(21));
        System.out.println(Pomocna.zbir(1, 100));
    }

    static int faktorijel(int n) {
        if (n <= 1) return 1;
        return n * faktorijel(n - 1);
    }

    static int fib(int n) {
        if (n < 2) return n;
        return fib(n - 1) + fib(n - 2);
    }

    static int nzd(int a, int b) {
        while (b != 0) {
            int t = a % b;
            a = b;
            b = t;
        }
        return a;
    }

    static double stepen(double osnova, int n) {
        double r = 1;
        for (int i = 0; i < n; i++) r = r * osnova;
        return r;
    }

    static boolean jeProst(int n) {
        if (n < 2) return false;
        for (int d = 2; d * d <= n; d++) {
            if (n % d == 0) return false;
        }
        return true;
    }

    static void pozdrav(int puta) {
        for (int i = 0; i < puta; i++) {
            if (i == 2) return;
            System.out.println("zdravo " + i);
        }
    }

    static int kvadrat(int x) {
        return x * x;
    }

    static double prosek(int a, int b) {
        return (a + b) / 2.0;
    }

    static int apsolutno(int x) {
        if (x < 0) {
            return -x;
        } else {
            return x;
        }
    }

    private static int znak(int x) {
        if (x > 0) return 1;
        if (x < 0) return -1;
        return 0;
    }
}

class Pomocna {
    static int dupliraj(int x) {
        return 2 * x;
    }

    public static int zbir(int od, int doBroja) {
        int s = 0;
        for (int i = od; i <= doBroja; i++) s += i;
        return s;
    }
}