import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Gym {

    private final int totalGymMembers;
    private Map<MachineType, Integer> availableMachines;

    Gym(int totalGymMembers, Map<MachineType, Integer> availableMachines) {
        this.totalGymMembers = totalGymMembers;
        this.availableMachines = availableMachines;
    }

    public void openForTheDay() {
        List<Thread> gymMemberRoutines = IntStream
                .rangeClosed(1, this.totalGymMembers)
                .mapToObj(id -> {
                    Member member = new Member(id);
                    return new Thread(() -> {
                        try {
                            member.performRoutine();
                        } catch (Exception e) {
                            System.out.println(e);
                        }
                    });
                })
                .collect(Collectors.toList());

        Thread supervisor = new Thread(this.createSupervisor(gymMemberRoutines));
        supervisor.start();

        gymMemberRoutines.forEach(Thread::start);
    }

    public Thread createSupervisor(List<Thread> threads) {
        Thread supervisor = new Thread(() -> {
            while (true) {
                List<String> runningThreads = threads.stream()
                        .filter(Thread::isAlive)
                        .map(thread -> thread.getName())
                        .collect(Collectors.toList());

                if (runningThreads.isEmpty())
                    break;

                System.out.println(Thread.currentThread().getName() + " " +
                        runningThreads.size() + " people are still working out!");

                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    System.out.println(e);
                }
            }

            System.out.println(Thread.currentThread().getName() +
                    " all threads have completed");
        });

        supervisor.setName("Gym Staff");

        return supervisor;
    }

    public static void main(String[] args) {

        Gym globoGym = new Gym(5, new HashMap<>() {
            {
                put(MachineType.LEGPRESSMACHINE, 5);
                put(MachineType.BARBELL, 5);
                put(MachineType.SQUATMACHINE, 5);
                put(MachineType.LEGEXTENSIONMACHINE, 5);
                put(MachineType.LEGCURLMACHINE, 5);
                put(MachineType.LATPULLDOWNMACHINE, 5);
                put(MachineType.CABLECROSSOVERMACHINE, 5);
            }
        });

        globoGym.openForTheDay();
    }

}
