package cn.bugstack.lottery.types.common;

public class Constants {

    public static final String SPLIT = ",";
    public static final String COLON = ":";
    public static final String SPACE = " ";
    public static final String UNDERLINE = "_";

    public static class RedisKey {
        public static final String ACTIVITY_KEY = "lottery_activity_key_";
        public static final String ACTIVITY_SKU_KEY = "lottery_activity_sku_key_";
        public static final String ACTIVITY_COUNT_KEY = "lottery_activity_count_key_";
        public static final String STRATEGY_KEY = "lottery_strategy_key_";
        public static final String STRATEGY_AWARD_KEY = "lottery_strategy_award_key_";
        public static final String STRATEGY_AWARD_LIST_KEY = "lottery_strategy_award_list_key_";
        public static final String STRATEGY_RATE_TABLE_KEY = "lottery_strategy_rate_table_key_";
        public static final String STRATEGY_RATE_RANGE_KEY = "lottery_strategy_rate_range_key_";
        public static final String RULE_TREE_VO_KEY = "lottery_rule_tree_vo_key_";
        public static final String STRATEGY_AWARD_COUNT_KEY = "lottery_strategy_award_count_key_";
        public static final String STRATEGY_AWARD_COUNT_QUERY_KEY = "lottery_strategy_award_count_query_key";
        public static final String STRATEGY_AWARD_STOCK_QUEUE_KEY = "lottery_strategy_award_stock_queue_key";
        public static final String ACTIVITY_ACCOUNT_LOCK = "lottery_activity_account_lock_";
        public static final String USER_CREDIT_ACCOUNT_LOCK = "lottery_user_credit_account_lock_";
        public static final String STRATEGY_ARMORY_ALGORITHM_KEY = "lottery_strategy_armory_algorithm_key_";
    }

}