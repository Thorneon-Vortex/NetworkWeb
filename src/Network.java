import com.oocourse.spec3.exceptions.*;
import com.oocourse.spec3.main.*;

import java.util.*;

public class Network implements NetworkInterface {
    private final HashMap<Integer, PersonInterface> persons = new HashMap<>();
    private int qtsum;//实时更新三元环的数量
    //记录每个人的最佳好友
    private final HashMap<Integer, Integer> bestAcquaintance = new HashMap<>();
    private final ArrayList<HashMap<Integer,PersonInterface>> blocks;//连通块集合
    private final HashMap<Integer, Integer> articleContributions =
        new HashMap<>(); // <articleId, contributorId(personId)>
    private final HashSet<Integer> articles = new HashSet<>(); // 仅用于快速存在性检查
    private final HashMap<Integer, OfficialAccountInterface> accounts = new HashMap<>();
    private HashMap<Integer,MessageInterface> messages = new HashMap<>();
    //1.保存所有已知表情（Emoji）ID的列表
    //2.热度列表
    //3.每一个id对应一个热度
    private HashMap<Integer,Integer> emojiHeadList = new HashMap<>();
    //4.保存所有已知Emoji对应的id
    private HashMap<Integer,Integer> emojiIdList = new HashMap<>();

    @Override
    public int queryTagValueSum(int personId, int tagId)
        throws PersonIdNotFoundException, TagIdNotFoundException {
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        } else if (!getPerson(personId).containsTag(tagId)) {
            throw new TagIdNotFoundException(tagId);
        } else {
            //return getPerson(personId).getTag(tagId).getValueSum();
            Tag t = (Tag) getPerson(personId).getTag(tagId);
            return t.getValueSum1();
        }
    }

    @Override
    public int queryCoupleSum() {
        //遍历BestAcquaintance，统计相互为最佳熟人的数目
        int sum = 0;
        for (Map.Entry<Integer, Integer> entry : bestAcquaintance.entrySet()) {
            int id1 = entry.getKey();
            int id2 = entry.getValue();
            if (bestAcquaintance.containsKey(id2) && bestAcquaintance.get(id2) == id1) {
                //如果反过来的键值对也存在，二元环数目+1
                sum++;
                //System.out.println(id1 + " " + id2);
            }
        }
        return sum / 2;//去重计数
    }

    @Override
    public int queryShortestPath(int id1, int id2)
        throws PersonIdNotFoundException, PathNotFoundException {
        // 参数校验
        if (!containsPerson(id1)) { throw new PersonIdNotFoundException(id1); }
        if (!containsPerson(id2)) { throw new PersonIdNotFoundException(id2); }

        // 相同ID直接返回0
        if (id1 == id2) { return 0; }

        // 获取Person对象
        PersonInterface p1 = getPerson(id1);
        PersonInterface p2 = getPerson(id2);

        // 路径不存在检查
        if (!isCircle(id1, id2)) {
            throw new PathNotFoundException(id1, id2);
        }

        // BFS计算最短路径
        return bfsShortestPath(p1, p2);
    }

    private int bfsShortestPath(PersonInterface start, PersonInterface end) {
        Queue<PersonInterface> queue = new LinkedList<>();
        HashMap<PersonInterface, Integer> distances = new HashMap<>();

        queue.offer(start);
        distances.put(start, 0);

        while (!queue.isEmpty()) {
            Person current = (Person) queue.poll();
            int currentDist = distances.get(current);

            for (PersonInterface neighbor : current.getAcquaintance()) {
                if (!distances.containsKey(neighbor)) {
                    if (neighbor.equals(end)) {
                        return currentDist + 1; // 找到终点
                    }
                    distances.put(neighbor, currentDist + 1);
                    queue.offer(neighbor);
                }
            }
        }
        return -1; // 理论上不会执行到这里（已通过isCircle检查）
    }

    @Override
    public boolean containsAccount(int id) {
        return accounts.containsKey(id);
    }

    @Override
    public void createOfficialAccount(int personId, int accountId, String name)
        throws PersonIdNotFoundException, EqualOfficialAccountIdException {
        // 参数检查
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        }
        if (containsAccount(accountId)) {
            throw new EqualOfficialAccountIdException(accountId);
        }
        // 创建账户
        OfficialAccount account = new OfficialAccount(personId, accountId, name);
        accounts.put(accountId, account);
        accounts.get(accountId).addFollower(getPerson(personId));
    }

    @Override
    public void deleteOfficialAccount(int personId,int accountId) throws PersonIdNotFoundException,
        OfficialAccountIdNotFoundException,DeleteOfficialAccountPermissionDeniedException {
        // 前置条件检查
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        }
        if (!containsAccount(accountId)) {
            throw new OfficialAccountIdNotFoundException(accountId);
        }

        OfficialAccountInterface account = accounts.get(accountId);
        if (account.getOwnerId() != personId) {
            throw new DeleteOfficialAccountPermissionDeniedException(personId, accountId);
        }

        // 执行删除
        accounts.remove(accountId);
    }

    @Override
    public void contributeArticle(int personId, int accountId, int articleId) throws
        PersonIdNotFoundException, OfficialAccountIdNotFoundException,
        EqualArticleIdException, ContributePermissionDeniedException {
        // 参数校验
        if (!containsPerson(personId)) { throw new PersonIdNotFoundException(personId); }
        if (!containsAccount(accountId)) {
            throw new OfficialAccountIdNotFoundException(accountId);
        }
        if (containsArticle(articleId)) { throw new EqualArticleIdException(articleId); }

        OfficialAccount account = (OfficialAccount) accounts.get(accountId);
        if (!account.containsFollower(getPerson(personId))) {
            throw new ContributePermissionDeniedException(personId, articleId);
        }

        // 更新数据
        articles.add(articleId);
        articleContributions.put(articleId, personId);
        account.addArticle(getPerson(personId), articleId);
        account.pushArticleToFollowers(articleId);
    }

    @Override
    public void deleteArticle(int personId, int accountId, int articleId) throws
        PersonIdNotFoundException, OfficialAccountIdNotFoundException,
        ArticleIdNotFoundException, DeleteArticlePermissionDeniedException {
        // 参数校验
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        }
        if (!containsAccount(accountId)) {
            throw new OfficialAccountIdNotFoundException(accountId);
        }

        OfficialAccount account = (OfficialAccount) accounts.get(accountId);
        if (!account.containsArticle(articleId)) {
            throw new ArticleIdNotFoundException(articleId);
        }

        if (account.getOwnerId() != personId) {
            throw new DeleteArticlePermissionDeniedException(personId, articleId);
        }


        // 执行删除操作
        account.removeArticle(articleId);
        //每个关注者的receivedArticles中移除该文章
        account.deleteArticleInFollowers(articleId);

        //articles.remove(articleId);
        int contributorId = articleContributions.get(articleId);

        // 更新贡献值
        account.decrementContribution(contributorId);
    }

    @Override
    public void followOfficialAccount(int personId, int accountId) throws
        PersonIdNotFoundException, OfficialAccountIdNotFoundException, EqualPersonIdException {
        // 参数检查
        if (!containsPerson(personId)) {
            throw new PersonIdNotFoundException(personId);
        }
        if (!containsAccount(accountId)) {
            throw new OfficialAccountIdNotFoundException(accountId);
        }

        OfficialAccountInterface account = accounts.get(accountId);
        if (account.containsFollower(getPerson(personId))) {
            throw new EqualPersonIdException(personId);
        }
        // 添加关注关系
        account.addFollower(getPerson(personId));
    }

    @Override
    public int queryBestContributor(int accountId)
        throws OfficialAccountIdNotFoundException {

        if (!containsAccount(accountId)) {
            throw new OfficialAccountIdNotFoundException(accountId);
        }

        OfficialAccount account = (OfficialAccount) accounts.get(accountId);


        return account.getBestContributor();
    }

    public PersonInterface[] getPersons() {
        if (persons.size() == 0) { return null; }
        PersonInterface[] tmp = new PersonInterface[persons.size()];
        int i = 0;
        for (PersonInterface p : persons.values()) {
            tmp[i++] = p;
        }
        return tmp;
    }

    @Override
    public List<Integer> queryReceivedArticles(int id) throws PersonIdNotFoundException {
        if (!containsPerson(id)) {
            throw new PersonIdNotFoundException(id);
        }
        return getPerson(id).queryReceivedArticles();
    }

    public Network() {
        blocks = new ArrayList<>();
        qtsum = 0;
    }

    @Override
    public boolean containsArticle(int id) {
        return articles.contains(id);
    }

    @Override
    public void modifyRelation(int id1, int id2, int value)
        throws PersonIdNotFoundException,
        EqualPersonIdException,
        RelationNotFoundException {
        // 前置条件检查
        if (!containsPerson(id1)) {
            throw new PersonIdNotFoundException(id1);
        }
        if (!containsPerson(id2)) {
            throw new PersonIdNotFoundException(id2);
        }
        if (id1 == id2) {
            throw new EqualPersonIdException(id1);
        }

        Person p1 = (Person) getPerson(id1);
        Person p2 = (Person) getPerson(id2);

        if (!p1.isLinked(p2)) {
            throw new RelationNotFoundException(id1, id2);
        }

        int originalValue = p1.queryValue(p2);
        int newValue = originalValue + value;

        if (newValue > 0) {
            // 更新关系值
            updateRelationValue(p1, p2, originalValue, newValue);
            manageBestAcquaintance(2,id1,id2,newValue,originalValue);
        } else {
            // 删除关系
            removeRelation(p1, p2,originalValue,newValue);
            removeFromTags(p1, p2);
        }
    }

    // 辅助方法：更新关系值
    private void updateRelationValue(Person p1, Person p2, int oldValue, int newValue) {
        // 更新p1的关系值
        p1.setValue(p2.getId(), newValue);
        // 更新p2的关系值
        p2.setValue(p1.getId(), newValue);//666
    }

    // 辅助方法：删除关系
    public void removeRelation(Person p1, Person p2,int originalValue,int newValue) {
        p1.removeAcquaintance(p2.getId());
        p2.removeAcquaintance(p1.getId());
        deleteBlock(p1.getId(), p2.getId());
        deleteTriple(p1.getId(), p2.getId());
        manageBestAcquaintance(1, p1.getId(), p2.getId(), originalValue,0);
    }

    // 辅助方法：处理标签解绑
    private void removeFromTags(Person p1, Person p2) {
        // 从p1的标签中移除p2
        for (TagInterface tag : p1.getTags()) {
            Tag t = (Tag) tag;
            if (t.hasPerson(p2)) {
                t.delPerson(p2);
            }
        }

        // 从p2的标签中移除p1
        for (TagInterface tag : p2.getTags()) {
            Tag t = (Tag) tag;
            if (t.hasPerson(p1)) {
                t.delPerson(p1);
            }
        }
    }

    @Override
    public boolean containsPerson(int id) { return persons.containsKey(id); }

    @Override
    public PersonInterface getPerson(int id) {
        return persons.get(id);//有则返回，否则返回null
    }

    @Override
    public void addPerson(PersonInterface person) throws EqualPersonIdException {
        if (containsPerson(person.getId())) {
            throw new EqualPersonIdException(person.getId());
        }
        persons.put(person.getId(), person);
        //创建新的连通块
        HashMap<Integer, PersonInterface> newblock = new HashMap<>();
        newblock.put(person.getId(), person);
        blocks.add(newblock);
    }

    @Override
    public void addRelation(int id1, int id2, int value)
        throws PersonIdNotFoundException, EqualRelationException {
        PersonInterface p1 = getPerson(id1);
        PersonInterface p2 = getPerson(id2);
        if (p1 == null) { throw new PersonIdNotFoundException(id1); }
        if (p2 == null) { throw new PersonIdNotFoundException(id2); }
        if (p1.isLinked(p2)) { throw new EqualRelationException(id1, id2); }
        ((Person) p1).addAcquaintance(p2, value);
        ((Person) p2).addAcquaintance(p1, value);
        if (!bestAcquaintance.containsKey(id1) || !bestAcquaintance.containsKey(id2)) {
            if (!bestAcquaintance.containsKey(id1)) {
                bestAcquaintance.put(id1, id2);
            }
            if (!bestAcquaintance.containsKey(id2)) {
                bestAcquaintance.put(id2, id1);
            }
        }
        manageBestAcquaintance(0, id1,id2,value,0);
        manageBlock(id1, id2);
        manageTriple(id1, id2);
    }

    public void deleteBlock(int id1, int id2) {
        HashMap<Integer, PersonInterface> dblock = null;
        for (HashMap<Integer, PersonInterface> block : blocks) {
            if (block.containsKey(id1) && block.containsKey(id2)) {
                dblock = block;
                break;
            }
        }
        if (dblock != null) {
            HashMap<Integer, PersonInterface> newblock = new HashMap<>();
            getOneBlock(id1, dblock, newblock);
            if (!newblock.containsKey(id2)) {
                dblock.keySet().removeAll(newblock.keySet());
                blocks.add(newblock);
            }
        }
    }

    //通过熟人获得一个全联通的块
    public void getOneBlock(int id, HashMap<Integer, PersonInterface> people,
        HashMap<Integer, PersonInterface> newblock) {
        Person myperson = (Person) getPerson(id);
        newblock.put(id, getPerson(id));
        for (PersonInterface person : myperson.getAcquaintance()) {
            if (people.containsKey(person.getId()) && !newblock.containsKey(person.getId())) {
                getOneBlock(person.getId(), people, newblock);
            }
        }
    }

    public void manageTriple(int id1, int id2) {
        for (int id : persons.keySet()) {
            if (id == id1 || id == id2) { continue; }
            if (persons.get(id).isLinked(getPerson(id1))
                && persons.get(id).isLinked(getPerson(id2))) {
                qtsum++;
            }
        }
    }

    public void manageBlock(int id1, int id2) {
        HashMap<Integer, PersonInterface> block1 = new HashMap<>();
        for (HashMap<Integer, PersonInterface> block : blocks) {
            if (block.containsKey(id1)) {
                block1 = block;
                break;
            }
        }
        // 如果id2不在block1中，则将block2合并到block1中
        if (!block1.containsKey(id2)) {
            HashMap<Integer, PersonInterface> block2 = new HashMap<>();
            for (HashMap<Integer, PersonInterface> block : blocks) {
                if (block.containsKey(id2)) {
                    block2 = block;
                    blocks.remove(block);
                    break;
                }
            }
            block1.putAll(block2);
        }
    }

    @Override
    public int queryValue(int id1, int id2)
        throws PersonIdNotFoundException, RelationNotFoundException {
        PersonInterface p1 = getPerson(id1);
        PersonInterface p2 = getPerson(id2);

        if (p1 == null) { throw new PersonIdNotFoundException(id1); }
        if (p2 == null) { throw new PersonIdNotFoundException(id2); }
        if (!p1.isLinked(p2)) { throw new RelationNotFoundException(id1, id2); }

        return p1.queryValue(p2);
    }

    public int myQueryValue(int id1, int id2) {
        PersonInterface p1 = getPerson(id1);
        PersonInterface p2 = getPerson(id2);
        return p1.queryValue(p2);//没有返回值为0
    }

    public boolean isCircle(int id1, int id2)
        throws PersonIdNotFoundException {
        if (!containsPerson(id1)) { throw new PersonIdNotFoundException(id1); }
        if (containsPerson(id1) && !containsPerson(id2)) {
            throw new PersonIdNotFoundException(id2);
        }
        for (HashMap<Integer, PersonInterface> block : blocks) {
            if (block.containsKey(id1) && block.containsKey(id2)) {
                return true;
            }
        }
        return false;
    }

    public void deleteTriple(int id1, int id2) {
        for (int id : persons.keySet()) {
            if (id == id1 || id == id2) { continue; }
            if (getPerson(id1).isLinked(persons.get(id)) &&
                getPerson(id2).isLinked(persons.get(id))) {
                qtsum--;
            }
        }
    }

    @Override
    public int queryTripleSum() { return qtsum; }

    @Override
    public void addTag(int personId, TagInterface tag)
        throws PersonIdNotFoundException, EqualTagIdException {
        PersonInterface person = getPerson(personId);
        if (person == null) {
            throw new PersonIdNotFoundException(personId);
        }
        if (person.containsTag(tag.getId())) {
            throw new EqualTagIdException(tag.getId());
        }
        person.addTag(tag);
    }

    public void addPersonToTag(int personId1, int personId2, int tagId)
        throws PersonIdNotFoundException, RelationNotFoundException,
        TagIdNotFoundException, EqualPersonIdException {
        // 参数校验
        PersonInterface p1 = getPerson(personId1);
        PersonInterface p2 = getPerson(personId2);

        if (p1 == null) { throw new PersonIdNotFoundException(personId1); }
        if (p2 == null) { throw new PersonIdNotFoundException(personId2); }
        if (personId1 == personId2) { throw new EqualPersonIdException(personId1); }
        if (!p2.isLinked(p1)) { throw new RelationNotFoundException(personId1, personId2); }

        // 获取目标tag
        TagInterface tag = p2.getTag(tagId);
        if (tag == null) { throw new TagIdNotFoundException(tagId); }

        // 检查是否已存在
        if (tag.hasPerson(p1)) {
            throw new EqualPersonIdException(personId1);
        }

        // 检查人数限制
        if (tag.getSize() <= 999) {
            tag.addPerson(p1);
        }
    }

    @Override
    public int queryTagAgeVar(int personId, int tagId)
        throws PersonIdNotFoundException, TagIdNotFoundException {
        PersonInterface person = getPerson(personId);
        if (person == null) {
            throw new PersonIdNotFoundException(personId);
        }
        if (!person.containsTag(tagId)) {
            throw new TagIdNotFoundException(tagId);
        }
        // 直接调用Tag的getAgeVar()方法
        return person.getTag(tagId).getAgeVar();
    }

    public void delPersonFromTag(int personId1, int personId2, int tagId)
        throws PersonIdNotFoundException, TagIdNotFoundException {
        // 参数校验
        PersonInterface p2 = getPerson(personId2);
        PersonInterface p1 = getPerson(personId1);
        if (p1 == null) {
            throw new PersonIdNotFoundException(personId1);
        }
        if (p2 == null) {
            throw new PersonIdNotFoundException(personId2);
        }
        TagInterface tag = p2.getTag(tagId);
        if (tag == null) {
            throw new TagIdNotFoundException(tagId);
        }
        if (!tag.hasPerson(p1)) {
            throw new PersonIdNotFoundException(personId1);
        }
        tag.delPerson(p1);
    }

    public void delTag(int personId, int tagId)
        throws PersonIdNotFoundException, TagIdNotFoundException {
        PersonInterface person = getPerson(personId);
        if (person == null) { throw new PersonIdNotFoundException(personId); }

        if (!person.containsTag(tagId)) {
            throw new TagIdNotFoundException(tagId);
        }
        person.delTag(tagId);
    }

    public int queryBestAcquaintance(int id)
        throws PersonIdNotFoundException, AcquaintanceNotFoundException {
        Person person = (Person) getPerson(id);
        if (person == null) { throw new PersonIdNotFoundException(id); }

        List<PersonInterface> acquaintances = person.getAcquaintance();
        if (acquaintances.isEmpty()) {
            throw new AcquaintanceNotFoundException(id);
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

    public Integer myQueryBestAcquaintance(int id) {
        Person person = (Person) getPerson(id);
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

    public void manageBestAcquaintance(int op,int id1, int id2,int value,int oldValue) {
        //op  == 0 添加,  == 1 删除, == 2 修改
        int bestId1 = bestAcquaintance.get(id1);//id1最好的熟人,可能是null
        int bestId2 = bestAcquaintance.get(id2);//id2最好的熟人，可能是null
        int bestValue1 = 0;//id1最好的熟人与id1的value
        int bestValue2 = 0;//id2最好的熟人与id2的value

        bestValue1 = myQueryValue(id1,bestId1);
        bestValue2 = myQueryValue(id2,bestId2);

        if (op == 0) { //添加
            if (bestValue1 < value || (bestValue1 == value && id2 < bestId1)) {
                bestAcquaintance.put(id1, id2);
            }
            //判断id1是否可以成为id2的最佳
            if (bestValue2 < value || (bestValue2 == value && id1 < bestId2)) {
                bestAcquaintance.put(id2, id1);
            }
            manageValueSum(0, id1, id2, value, oldValue);
        } else if (op == 1) {
            if (bestId1 == id2) {
                Integer bestId = null;
                bestId = myQueryBestAcquaintance(id1);
                if (bestId != null) { bestAcquaintance.put(id1, bestId); }
                else { bestAcquaintance.remove(id1); }
            }
            if (bestId2 == id1) {
                Integer bestId = null;
                bestId = myQueryBestAcquaintance(id2);
                if (bestId != null) { bestAcquaintance.put(id2, bestId); }
                else { bestAcquaintance.remove(id2); }
            }
            manageValueSum(1, id1, id2, value, oldValue);
        } else {
            int bestId11 = value;
            bestId11 = myQueryBestAcquaintance(id1);
            bestAcquaintance.put(id1, bestId11);
            int bestId22 = value;
            bestId22 = myQueryBestAcquaintance(id2);
            bestAcquaintance.put(id2, bestId22);
            manageValueSum(2, id1, id2, value, oldValue);
        }
    }

    private void manageValueSum(int op,int id1, int id2,int value,int oldValue) {
        if (0 == op) {
            for (PersonInterface p : persons.values()) {
                Person p1 = (Person) p;
                for (TagInterface t : p1.getTags()) {
                    Tag t1 = (Tag) t;
                    //int valueSum = t1.getValueSum1();//得到valueSum
                    if (t1.hasPerson(getPerson(id1)) && t1.hasPerson(getPerson(id2))) {
                        t1.setValueSum(t1.getValueSum1() + 2 * value);
                    }
                }
            }
        } else if (1 == op) {
            for (PersonInterface p : persons.values()) {
                Person p1 = (Person) p;
                for (TagInterface t : p1.getTags()) {
                    Tag t1 = (Tag) t;
                    //int valueSum = t1.getValueSum1();//得到valueSum
                    if (t1.hasPerson(getPerson(id1)) && t1.hasPerson(getPerson(id2))) {
                        t1.setValueSum(t1.getValueSum1() - 2 * value);
                    }
                }
            }
        } else if (2 == op) {
            for (PersonInterface p : persons.values()) {
                Person p1 = (Person) p;
                for (TagInterface t : p1.getTags()) {
                    Tag t1 = (Tag) t;
                    //int valueSum = t1.getValueSum1();//得到valueSum
                    if (t1.hasPerson(getPerson(id1)) && t1.hasPerson(getPerson(id2))) {
                        t1.setValueSum(t1.getValueSum1() + 2 * (value - oldValue));
                    }
                }
            }
        }
    }

    @Override
    public boolean containsMessage(int id) {
        return messages.containsKey(id);
    }

    @Override
    public void addMessage(MessageInterface message) throws EqualMessageIdException,
        EmojiIdNotFoundException,
        EqualPersonIdException, ArticleIdNotFoundException {
        if (containsMessage(message.getId())) {
            throw new EqualMessageIdException(message.getId());
        }
        if ((message instanceof EmojiMessageInterface) &&
            !containsEmojiId(((EmojiMessageInterface)message).getEmojiId())) {
            throw new EmojiIdNotFoundException(message.getId());
        }
        if ((message instanceof ForwardMessageInterface) &&
            !containsArticle(((ForwardMessageInterface) message).getArticleId())) {
            throw new ArticleIdNotFoundException(((ForwardMessageInterface) message)
            .getArticleId());
        }
        if ((message instanceof ForwardMessageInterface) &&
            !message.getPerson1().getReceivedArticles()
            .contains(((ForwardMessageInterface)message).getArticleId())) {
            throw new ArticleIdNotFoundException(((ForwardMessageInterface)message).getArticleId());
        }

        if (message.getType() == 0 && message.getPerson1().equals(message.getPerson2())) {
            throw new EqualPersonIdException(message.getPerson1().getId());
        }
        messages.put(message.getId(), message);
        if (message instanceof EmojiMessageInterface) {
            emojiIdList.put(((EmojiMessageInterface) message).getEmojiId(),message.getId());
        }
    }

    @Override
    public MessageInterface getMessage(int id) {
        if (containsMessage(id)) { return messages.get(id); }
        return null;
    }

    @Override
    public void sendMessage(int id) throws RelationNotFoundException,
        MessageIdNotFoundException, TagIdNotFoundException {
        if (!containsMessage(id)) { throw new MessageIdNotFoundException(id); }
        MessageInterface message = getMessage(id);
        if (message.getType() == 0 && !message.getPerson1().isLinked(message.getPerson2())) {
            throw new RelationNotFoundException(message.getPerson1().getId(),
            message.getPerson2().getId());
        }
        if (message.getType() == 1 && !message.getPerson1().containsTag(message.getTag().getId())) {
            throw new TagIdNotFoundException(message.getTag().getId());
        }
        if (message.getType() == 0 && !message.getPerson1().equals(message.getPerson2())) {
            messages.remove(id);
            message.getPerson1().addSocialValue(message.getSocialValue());
            message.getPerson2().addSocialValue(message.getSocialValue());
            if (message instanceof RedEnvelopeMessageInterface) {
                //发红包
                message.getPerson1().addMoney(-((RedEnvelopeMessageInterface) message).getMoney());
                message.getPerson2().addMoney(((RedEnvelopeMessageInterface) message).getMoney());
            }
            if (message instanceof ForwardMessageInterface) {
                ((Person) message.getPerson2())
                    .addReceivedArticle(((ForwardMessageInterface) message)
                    .getArticleId());
            }
            if (message instanceof EmojiMessageInterface) {
                emojiHeadList.put(((EmojiMessageInterface) message).getEmojiId(),
                    emojiHeadList.get(((EmojiMessageInterface) message).getEmojiId()) + 1);
                emojiIdList.put(((EmojiMessageInterface) message).getEmojiId(),
                    ((EmojiMessageInterface) message).getId());
            }
            ((Person)message.getPerson2()).addMessage(message);
        }
        if (message.getType() == 1) {
            messages.remove(id);
            message.getPerson1().addSocialValue(message.getSocialValue());
            ArrayList<PersonInterface> tmp = ((Tag)message.getTag()).getPersons();
            tmp.forEach(person -> person.addSocialValue(message.getSocialValue()));
            if (message instanceof RedEnvelopeMessageInterface && message.getTag().getSize() > 0) {
                int i = ((RedEnvelopeMessageInterface) message).getMoney()
                    / message.getTag().getSize();
                message.getPerson1().addMoney(-i * message.getTag().getSize());
                tmp.forEach(person -> person.addMoney(i));
            }
            if (message instanceof ForwardMessageInterface && message.getTag().getSize() > 0) {
                tmp.forEach(person -> ((Person)person)
                    .addReceivedArticle(((ForwardMessageInterface)message).getArticleId()));
            }
            if (message instanceof EmojiMessageInterface) {
                emojiHeadList.put(((EmojiMessageInterface) message).getEmojiId(),
                    emojiHeadList.get(((EmojiMessageInterface) message).getEmojiId() + 1));
                emojiIdList.put(((EmojiMessageInterface) message).getEmojiId(),
                    ((EmojiMessageInterface) message).getId());
                tmp.forEach(person -> ((Person)person).addMessage(message));
            }
        }
    }

    @Override
    public int querySocialValue(int id) throws PersonIdNotFoundException {
        if (!containsPerson(id)) { throw new PersonIdNotFoundException(id); }
        return getPerson(id).getSocialValue();
    }

    @Override
    public List<MessageInterface> queryReceivedMessages(int id) throws PersonIdNotFoundException {
        if (!containsPerson(id)) { throw new PersonIdNotFoundException(id); }
        return getPerson(id).getReceivedMessages();
    }

    @Override
    public boolean containsEmojiId(int id) {
        return emojiHeadList.containsKey(id);
    }

    @Override
    public void storeEmojiId(int id) throws EqualEmojiIdException {
        if (containsEmojiId(id)) { throw new EqualEmojiIdException(id); }
        emojiHeadList.put(id, 0);
    }

    @Override
    public int queryMoney(int id) throws PersonIdNotFoundException {
        if (!containsPerson(id)) { throw new PersonIdNotFoundException(id); }
        return getPerson(id).getMoney();
    }

    @Override
    public int queryPopularity(int id) throws EmojiIdNotFoundException {
        if (!containsEmojiId(id)) { throw new EmojiIdNotFoundException(id); }
        return emojiHeadList.get(id);
    }

    @Override
    public int deleteColdEmoji(int limit) {
        Iterator<Map.Entry<Integer, Integer>> iterator = emojiHeadList.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<Integer, Integer> entry = iterator.next();
            int emojiId = entry.getKey();
            int popularity = entry.getValue();

            if (popularity < limit) {
                iterator.remove(); //  安全删除

                //利用迭代器遍历messages
                Iterator<Map.Entry<Integer, MessageInterface>> iterator1 =
                    messages.entrySet().iterator();
                //如果有某个message的emojiId等于emojiId，则删除该message
                if (emojiIdList.containsKey(emojiId)) {
                    messages.remove(emojiIdList.get(emojiId));
                }
            }
        }
        return emojiHeadList.size();
    }

    //getMessages() 返回一个 MessageInterface 数组，该数组是 Network 中 messages 数组的浅拷贝
    public MessageInterface[] getMessages() {
        return messages.values().toArray(new MessageInterface[0]);
    }

    //getEmojiIdList() 返回一个 int 数组，该数组是 Network 中 emojiIdList 数组的浅拷贝。
    public int[] getEmojiIdList() {
        //返回emojiHeadList的key
        Integer[] tmp = emojiHeadList.keySet().toArray(new Integer[0]);
        //利用stream，转为int数组
        return Arrays.stream(tmp).mapToInt(Integer::intValue).toArray();

    }

    //getEmojiHeatList() 返回一个 int 数组，该数组是 Network 中 emojiHeatList 数组的浅拷贝
    public int[] getEmojiHeatList() {
        //返回emojiHeatList的value
        Integer[] tmp = emojiHeadList.values().toArray(new Integer[0]);
        //利用stream，转为int数组
        return Arrays.stream(tmp).mapToInt(Integer::intValue).toArray();
    }
}

