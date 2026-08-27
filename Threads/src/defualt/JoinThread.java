package defualt;

public class JoinThread {
	public static void main(String [] args) {
		Thread workers = new Thread(() ->{
			for(int i = 1; i<= 5; i++) {
				System.out.print("Worker: " + i + "\n");
				try {
					Thread.sleep(1000);
				} catch (InterruptedException ex) {
					ex.printStackTrace();
				}
			}
		});
		
		workers.start();
		
		try {
			workers.join();
		} catch (InterruptedException ex) {
			ex.printStackTrace();
		}
	}
	
}
