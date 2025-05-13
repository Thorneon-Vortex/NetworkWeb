import com.oocourse.spec3.main.PersonInterface;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class MyUtil {
    private MyUtil() {
    }

    public static Integer myQueryBestAcquaintance(int id,Person person) {
        if (person == null) { return null; }

        List<PersonInterface> acquaintances = person.getAcquaintance();
        if (acquaintances.isEmpty()) {
            return null;
        }

        int maxValue = Integer.MIN_VALUE;
        int bestId = Integer.MAX_VALUE;

        for (int i = 0; i < acquaintances.size(); i++) {
            int currentValue = person.queryValue(acquaintances.get(i));
            int currentId = acquaintances.get(i).getId();

            if (currentValue > maxValue ||
                (currentValue == maxValue && currentId < bestId)) {
                maxValue = currentValue;
                bestId = currentId;
            }
        }
        return bestId;
    }

    public static int myQueryValue(PersonInterface p1,PersonInterface p2) {
        return p1.queryValue(p2);
    }

    public static int bfsShortestPath(PersonInterface start, PersonInterface end) {
        Queue<PersonInterface> queue = new LinkedList<>();
        HashMap<PersonInterface, Integer> distances = new HashMap<>();

        queue.offer(start);
        distances.put(start, 0);

        while (!queue.isEmpty()) {
            Person current = (Person) queue.poll();
            int currentDist = distances.get(current);

            for (PersonInterface neighbor : current.getAcquaintance()) {
                if (!distances.containsKey(neighbor)) {
                    if (neighbor.equals(end)) { return currentDist + 1; }
                    distances.put(neighbor, currentDist + 1);
                    queue.offer(neighbor);
                }
            }
        }
        return -1;
    }

}
