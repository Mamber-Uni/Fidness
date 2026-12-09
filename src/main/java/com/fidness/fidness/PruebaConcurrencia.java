package com.fidness.fidness;

public class PruebaConcurrencia {

    public static void main(String[] args)
            throws InterruptedException {

        Thread cliente1 = new Thread(() ->
                ClienteFidness.main(new String[0]));

        Thread cliente2 = new Thread(() ->
                ClienteFidness.main(new String[0]));

        Thread cliente3 = new Thread(() ->
                ClienteFidness.main(new String[0]));

        cliente1.start();
        cliente2.start();
        cliente3.start();

        cliente1.join();
        cliente2.join();
        cliente3.join();

        System.out.println("Prueba finalizada.");
    }
}
