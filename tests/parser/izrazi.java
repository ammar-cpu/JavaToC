// Test parsera za izraze: prioritet, asocijativnost, unarni operatori i kast.
class Izrazi {
    public static void main(String[] args) {
        int a = 7;
        int b = 2;
        double d = 1.5;
        boolean p = true;
        boolean q = false;
        System.out.println(1 + 2 * 3);
        System.out.println((1 + 2) * 3);
        System.out.println(a - b - 1);
        System.out.println(a / b * b);
        System.out.println(a % b + 1);
        System.out.println(-a * b);
        System.out.println(- -a);
        System.out.println(-2147483648);
        System.out.println((int) d + 1);
        System.out.println((int) -d);
        System.out.println((double) a / b);
        System.out.println(a < b == p);
        System.out.println(a + 1 <= b * 4);
        System.out.println(p || q && !p);
        System.out.println(!p == q);
        System.out.println(!(p || q));
        System.out.println("zbir: " + a + b);
        System.out.println(a + b + " zbir");
        A x = new A();
        System.out.println(x.v + x.dupla(a) * 2);
        System.out.println(x != null && x.v == 0);
    }
}

class A {
    int v;
    int dupla(int n) { return n * 2; }
}
