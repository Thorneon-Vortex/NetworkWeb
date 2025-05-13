import com.oocourse.spec3.main.PersonInterface;
import com.oocourse.spec3.main.TagInterface;

import java.util.ArrayList;
import java.util.HashMap;

public class Tag implements TagInterface {
    private final int id;
    //id,person
    private final HashMap<Integer,PersonInterface> persons = new HashMap<>();
    private int valueSum = 0;

    public Tag(int id) { this.id = id; }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof TagInterface && ((TagInterface) obj).getId() == id;
    }

    @Override
    public void addPerson(PersonInterface person) {
        if (!hasPerson(person)) {
            for (PersonInterface p : persons.values()) {
                if (p.isLinked(person)) { valueSum += 2 * person.queryValue(p); }
            }
            persons.put(person.getId(),person);

        }
    }

    public int getValueSum1() {
        return valueSum;
    }

    public void setValueSum(int value) {
        valueSum = value;
    }

    @Override
    public boolean hasPerson(PersonInterface person) {
        return persons.containsKey(person.getId());
    }

    @Override
    public int getAgeMean() {
        if (persons.isEmpty()) { return 0; }
        int sum = persons.values().stream().mapToInt(PersonInterface::getAge).sum();
        return sum / persons.size();
    }

    @Override
    public int getAgeVar() {
        if (persons.isEmpty()) { return 0; }
        int mean = getAgeMean();
        int sum = persons.values().stream()
            .mapToInt(p -> (p.getAge() - mean) * (p.getAge() - mean)).sum();
        return sum / persons.size();
    }

    @Override
    public void delPerson(PersonInterface person) {
        persons.remove(person.getId());

        for (PersonInterface p : persons.values()) {
            if (p.isLinked(person)) { valueSum -= 2 * person.queryValue(p); }
        }

        //manageValue(person,0,1);
    }

    @Override
    public int getSize() {
        return persons.size();
    }

    @Override
    public int getValueSum() {
        //一个标签中有联系(相互是熟人）的人的总数
        if (persons.isEmpty()) { return 0; }
        int sum = 0;
        for (PersonInterface p1 : persons.values()) {
            for (PersonInterface p2 : persons.values()) {
                if (p1.isLinked(p2)) {
                    sum += p1.queryValue(p2);
                }
            }
        }
        return sum;
    }

    public ArrayList<PersonInterface> getPersons() {
        return new ArrayList<>(persons.values());
    }

}
