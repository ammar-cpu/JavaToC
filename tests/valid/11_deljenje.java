class Deljenje {
    public static void main(String[] args) {
        int min = -2147483647 - 1;
        System.out.println(deli(min, -1));
        System.out.println(ostatak(min, -1));
        System.out.println(deli(min, 1));
        System.out.println(deli(7, -1));
        System.out.println(ostatak(7, -1));
        System.out.println(deli(-7, 2));
        System.out.println(ostatak(-7, 2));
        System.out.println(ostatak(7, -2));
        double d = deli(9, 2);
        System.out.println(d);
        System.out.println(9 / 2.0);
    }

    // parametri, da gcc ne bi izracunao deljenje unapred
    static int deli(int a, int b) { return a / b; }
    static int ostatak(int a, int b) { return a % b; }
}
