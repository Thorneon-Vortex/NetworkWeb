import com.oocourse.spec3.main.OfficialAccountInterface;
import com.oocourse.spec3.main.PersonInterface;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public class OfficialAccount implements OfficialAccountInterface {

    // 基础字段
    private final int ownerId;
    private final int id;
    private final String name;

    // 关注者系统（需保证唯一性）
    //键是用户ID，值是Person对象，这样可以快速检查是否存在，并关联贡献值。
    private final HashMap<Integer, PersonInterface> followersMap = new HashMap<>();  // <用户ID, 用户对象>
    //键是用户ID，值是贡献值
    private HashMap<Integer, Integer> contributions = new HashMap<>();// <用户ID, 贡献值>

    // 文章系统
    //用HashSet 存储唯一的文章ID
    private final HashSet<Integer> articles = new HashSet<>();  // 已发布文章ID集合

    public OfficialAccount(int ownerId, int id, String name) {
        this.ownerId = ownerId;
        this.id = id;
        this.name = name;
    }

    public void decrementContribution(int personId) {
        if (contributions.containsKey(personId)) {
            int count = contributions.get(personId) - 1;
            contributions.put(personId, count);
        }
    }

    public void deleteArticleInFollowers(int articleId) {
        for (PersonInterface person : followersMap.values()) {
            //强制类型转换
            ((Person) person).deleteReceivedArticle(articleId);
        }
    }

    public HashMap<Integer, Integer> getContributions() {
        return contributions;
    }

    @Override
    public int getOwnerId() {
        return ownerId;
    }

    @Override
    public void addFollower(PersonInterface person) {
        //添加关注者
        int pid = person.getId();
        if (!followersMap.containsKey(pid)) {
            //throw new EqualPersonIdException(pid);

            followersMap.put(pid, person);
            contributions.put(pid, 0);
        }
    }

    @Override
    public boolean containsFollower(PersonInterface person) {
        //查询是否包含关注者
        return followersMap.containsKey(person.getId());
    }

    @Override
    public void addArticle(PersonInterface person, int id) {
        //添加文章
        if (!containsArticle(id)) {
            articles.add(id);

            contributions.put(person.getId(), contributions.get(person.getId()) + 1);
        }
    }

    //把指定文章推送到关注者
    public void pushArticleToFollowers(int id) {
        for (PersonInterface person : followersMap.values()) {
            //强制类型转换
            ((Person) person).addReceivedArticle(id);
        }
    }

    @Override
    public boolean containsArticle(int id) {
        //查询是否包含文章
        return articles.contains(id);
    }

    @Override
    public void removeArticle(int id) {
        if (containsArticle(id)) {
            articles.remove(id);
        }
    }

    @Override
    public int getBestContributor() {
        int maxContribution = -1;
        int bestId = Integer.MAX_VALUE;

        for (Map.Entry<Integer, Integer> entry : contributions.entrySet()) {
            int currentId = entry.getKey();
            int currentContribution = entry.getValue();

            if (currentContribution > maxContribution ||
                (currentContribution == maxContribution && currentId < bestId)) {
                maxContribution = currentContribution;
                bestId = currentId;
            }
        }

        return bestId;
    }
}
