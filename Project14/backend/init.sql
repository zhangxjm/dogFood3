-- 剧本杀系统初始化SQL
-- 数据库已由Docker自动创建

-- 注意：此SQL仅用于参考，实际数据通过Django migrations和管理命令创建

-- 分类数据示例
-- INSERT INTO categories (name, description, sort_order, is_active, created_at, updated_at) VALUES
-- ('推理本', '悬疑推理类剧本，需要玩家通过线索破案', 1, 1, NOW(), NOW()),
-- ('情感本', '情感沉浸类剧本，注重剧情体验', 2, 1, NOW(), NOW()),
-- ('恐怖本', '恐怖惊悚类剧本，氛围刺激', 3, 1, NOW(), NOW()),
-- ('欢乐本', '轻松欢乐类剧本，适合朋友聚会', 4, 1, NOW(), NOW()),
-- ('机制本', '包含特殊游戏机制的剧本', 5, 1, NOW(), NOW()),
-- ('阵营本', '分阵营对抗类剧本', 6, 1, NOW(), NOW());

-- 标签数据示例
-- INSERT INTO tags (name, color, is_active, created_at) VALUES
-- ('硬核', '#409EFF', 1, NOW()),
-- ('新手', '#67C23A', 1, NOW()),
-- ('烧脑', '#F56C6C', 1, NOW()),
-- ('沉浸', '#E6A23C', 1, NOW()),
-- ('反转', '#909399', 1, NOW()),
-- ('演绎', '#409EFF', 1, NOW());

-- 剧本数据示例
-- INSERT INTO scripts (title, description, category_id, difficulty, min_players, max_players, duration, price, status, is_hot, is_recommended, view_count, play_count, average_rating, review_count, created_at, updated_at) VALUES
-- ('窗边的女人', '根据真实案件改编的经典推理本，每个角色都有不为人知的秘密...', 1, 'medium', 6, 6, 240, 128.00, 'active', 1, 1, 1500, 320, 4.8, 156, NOW(), NOW()),
-- ('年轮', '硬核推理天花板，需要玩家梳理时间线，揭开轮回的真相...', 1, 'hard', 5, 5, 300, 158.00, 'active', 1, 0, 2000, 450, 4.9, 230, NOW(), NOW());
