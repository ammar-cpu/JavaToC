// unutrasnji blok ne sme da sakrije promenljivu
class P {
    public static void main(String[] args) {
        int x = 1; { int x = 2; }
    }
}
