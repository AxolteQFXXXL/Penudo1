/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package axelloide;
import java.util.concurrent.*;
/**
 *
 * @author axel.lozano
 */
public class problemaBabuinos {
    public static void main(String[]args){
        Cuerda cuerda= new Cuerda();
        Babuino [] monos= new Babuino[10];
        Thread [] hilos= new Thread[10];
        
        for(byte a=0; a<monos.length;a++){
            if(a%2==0){
                monos[a]=new Babuino(cuerda, 'n');
                hilos[a]=new Thread(monos[a], "mono "+a+" n");
            }else{
                monos[a]=new Babuino(cuerda, 's');
                hilos[a]=new Thread(monos[a], "mono "+a+" s");
            }
            
            
        }
        
        for(Thread t: hilos){
            t.start();
        }
        
    }
    
    private static class Babuino implements Runnable{
        private Cuerda c;
        private char lado;
        
        public Babuino(Cuerda cuerda, char l){
            this.c=cuerda;
            this.lado=l;
            
        }
        
        public void run(){
            try{
                if(lado=='n'){
                    c.subirNorte();
                    c.viajeNorteSur();
                }else{
                    c.subirSur();
                    c.viajeSurNorte();
                }
            
            }catch(InterruptedException ie){
                System.out.println(ie);
            }
        
        }
        
        
    }
    
    private static class Cuerda{
        private Semaphore tomado= new Semaphore(5);
        private Semaphore enfrentamiento= new Semaphore(1);
        private Semaphore esperanPeleaN= new Semaphore(1);
        private Semaphore esperanPeleaS= new Semaphore(1);
        private Semaphore mutex= new Semaphore(1);
        private int destinoN=0;
        private int destinoS=0;
        private int cantCuerdaN=0;
        private int cantCuerdaS=0;
        
        
        public Cuerda(){
        }
        
        public void subirNorte() throws InterruptedException{
            tomado.acquire();
            mutex.acquire();
            cantCuerdaN++;
            System.out.println("Se sube: "+Thread.currentThread().getName());
            mutex.release();
            
            
        }
        
        public void subirSur() throws InterruptedException{
            tomado.acquire();
            mutex.acquire();
            cantCuerdaS++;
            System.out.println("Se sube: "+Thread.currentThread().getName());
            mutex.release();
        }
        
        public void viajeNorteSur() throws InterruptedException{
            mutex.acquire();
            if(cantCuerdaS>0){
                System.out.println("entro if "+Thread.currentThread().getName());
                //va hacia peleaN
                mutex.release();
                esperanPeleaN.acquire();
                peleaN();
                esperanPeleaN.release();
                tomado.release();
            }else{
                System.out.println("entro else "+Thread.currentThread().getName());
                bajarseNorte();
                mutex.release();
            }
            
        
        }
        
        public void viajeSurNorte() throws InterruptedException{
            mutex.acquire();
            if(cantCuerdaN>0){
                System.out.println("entro if "+Thread.currentThread().getName());
                //va hacia peleaS
                mutex.release();
                esperanPeleaS.acquire();
                peleaS();
                esperanPeleaS.release();
                
                tomado.release();
            }else{
                System.out.println("entro else "+Thread.currentThread().getName());
                bajarseSur();
                mutex.release();
            }
            
        }
        
        public void bajarseSur() throws InterruptedException{
            destinoS++;
            cantCuerdaS--;
            System.out.println("Se baja: "+Thread.currentThread().getName());
        }
        
        public void bajarseNorte() throws InterruptedException{
            destinoN++;
            cantCuerdaN--;
            System.out.println("Se baja: "+Thread.currentThread().getName());
        }
        
        public void peleaN() throws InterruptedException{
            enfrentamiento.acquire();
            System.out.println("se pelea: "+Thread.currentThread().getName());
            mutex.acquire();
            cantCuerdaN--;
            mutex.release();
        }
        
        public void peleaS() throws InterruptedException{
            enfrentamiento.release();
            System.out.println("se pelea: "+Thread.currentThread().getName());
            mutex.acquire();
            cantCuerdaS--;
            mutex.release();
        }
        
        
        
        
    }
}
