// obe metode odgovaraju, nijedna nije specificnija
class P {
    public static void main(String[] args) {
        f(1, 1);
    }
    static void f(int a, double b) { }
    static void f(double a, int b) { }
}
