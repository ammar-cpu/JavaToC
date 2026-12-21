// lokalna promenljiva ne sme da sakrije parametar
class P {
    public static void main(String[] args) {
        f(1);
    }
    static void f(int a) { int a = 2; }
}
