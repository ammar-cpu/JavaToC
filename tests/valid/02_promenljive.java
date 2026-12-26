class Promenljive {
    public static void main(String[] args) {
        int a = 17;
        int b = 5;
        System.out.println(a + b);
        System.out.println(a - b);
        System.out.println(a * b);
        System.out.println(a / b);
        System.out.println(a % b);
        System.out.println(-a / b);
        System.out.println(-a % b);

        double x = 2.5;
        double y = a;
        System.out.println(x * 2);
        System.out.println(y / 4);
        System.out.println(a / 2.0);
        System.out.println(0.1 + 0.2);
        System.out.println(1.0 / 3);
        System.out.println(10000000.0 + 0.5);
        System.out.println((int) 3.99);
        System.out.println((int) -3.99);
        System.out.println((double) a);

        boolean t = a > b;
        boolean f = a == b;
        System.out.println(t);
        System.out.println(f);
        System.out.println(t && !f);
        System.out.println(f || a != b);

        int c;
        c = 10;
        c += 5;
        c -= 3;
        c++;
        c++;
        c--;
        System.out.println(c);

        double d = 1;
        d += 0.5;
        d -= 0.25;
        d++;
        System.out.println(d);

        int max = 2147483647;
        max++;
        System.out.println(max);
        System.out.println(2147483647 + 1);

        System.out.print("a = ");
        System.out.print(a);
        System.out.println();
        System.out.println("a + b = " + (a + b) + ", x = " + x + ", t = " + t);
        System.out.println("navodnici \" i \\ kosa crta\tposle taba");
    }
}