-- 理阶 1.9.4 种子内容库（只读公开内容；仅发布者可通过管理通道写入）
create table if not exists public.seed_stages (
  id text primary key,
  title text not null,
  description text not null default '',
  sort_order int not null default 0
);
create table if not exists public.seed_clusters (
  id text primary key,
  stage_id text not null references public.seed_stages(id) on delete cascade,
  title text not null,
  category text not null,
  color text not null,
  sort_order int not null default 0
);
create table if not exists public.seed_points (
  id text primary key,
  cluster_id text not null references public.seed_clusters(id) on delete cascade,
  card_id text not null,
  title text not null,
  summary text not null,
  aliases jsonb not null default '[]'::jsonb,
  related_point_ids jsonb not null default '[]'::jsonb,
  constellation_name text not null default '',
  level text not null,
  recommended boolean not null default false,
  sort_order int not null default 0
);
create table if not exists public.seed_cards (
  id text primary key,
  title text not null,
  summary text not null,
  body text not null,
  category text not null,
  level text not null,
  tags jsonb not null default '[]'::jsonb,
  art text not null,
  read_minutes int not null default 1,
  subject_label text not null,
  seed_cluster_id text not null references public.seed_clusters(id) on delete cascade
);
create table if not exists public.content_meta (
  id int primary key default 1 check (id = 1),
  version int not null,
  published_at timestamptz not null default now(),
  note text not null default ''
);
create index if not exists seed_clusters_stage_idx on public.seed_clusters(stage_id, sort_order);
create index if not exists seed_points_cluster_idx on public.seed_points(cluster_id, sort_order);
create index if not exists seed_cards_cluster_idx on public.seed_cards(seed_cluster_id);
alter table public.seed_points add column if not exists related_point_ids jsonb not null default '[]'::jsonb;
alter table public.seed_points add column if not exists constellation_name text not null default '';

alter table public.seed_stages enable row level security;
alter table public.seed_clusters enable row level security;
alter table public.seed_points enable row level security;
alter table public.seed_cards enable row level security;
alter table public.content_meta enable row level security;

revoke all on public.seed_stages, public.seed_clusters, public.seed_points, public.seed_cards, public.content_meta from anon, authenticated;
grant select on public.seed_stages, public.seed_clusters, public.seed_points, public.seed_cards, public.content_meta to anon, authenticated;

drop policy if exists "seed_stages_public_read" on public.seed_stages;
create policy "seed_stages_public_read" on public.seed_stages for select to anon, authenticated using (true);
drop policy if exists "seed_clusters_public_read" on public.seed_clusters;
create policy "seed_clusters_public_read" on public.seed_clusters for select to anon, authenticated using (true);
drop policy if exists "seed_points_public_read" on public.seed_points;
create policy "seed_points_public_read" on public.seed_points for select to anon, authenticated using (true);
drop policy if exists "seed_cards_public_read" on public.seed_cards;
create policy "seed_cards_public_read" on public.seed_cards for select to anon, authenticated using (true);
drop policy if exists "content_meta_public_read" on public.content_meta;
create policy "content_meta_public_read" on public.content_meta for select to anon, authenticated using (true);

begin;
delete from public.seed_cards;
delete from public.seed_points;
delete from public.seed_clusters;
delete from public.seed_stages;
delete from public.content_meta;

insert into public.seed_stages (id, title, description, sort_order) values
  ('junior', '初中', '打基础、建立直觉，覆盖初中阶段的核心学科与通识。', 1),
  ('senior', '高中', '深化概念与推理，衔接高考与大学先修。', 2),
  ('university', '大学', '面向大学低年级的通识与专业入门。', 3),
  ('vocational', '职业教育', '面向职业岗位的实务与技能基础。', 4);

insert into public.seed_clusters (id, stage_id, title, category, color, sort_order) values
  ('junior-math', 'junior', '数学', 'math', '#E6B450', 1),
  ('junior-physics', 'junior', '物理', 'physics', '#5B9CF6', 2),
  ('junior-biology', 'junior', '生物', 'biology', '#4FCB8A', 3),
  ('junior-chemistry', 'junior', '化学', 'chemistry', '#F08A5D', 4),
  ('junior-earth', 'junior', '天文与地球', 'earth', '#A78BFA', 5),
  ('junior-economics', 'junior', '经济与决策', 'economics', '#4FD1C5', 6),
  ('junior-learning', 'junior', '学习与心理', 'learning', '#F472B6', 7),
  ('junior-tech', 'junior', '计算机与逻辑', 'tech', '#7C8CF8', 8),
  ('senior-math', 'senior', '数学', 'math', '#E6B450', 1),
  ('senior-physics', 'senior', '物理', 'physics', '#5B9CF6', 2),
  ('senior-biology', 'senior', '生物', 'biology', '#4FCB8A', 3),
  ('senior-chemistry', 'senior', '化学', 'chemistry', '#F08A5D', 4),
  ('senior-earth', 'senior', '天文与地球', 'earth', '#A78BFA', 5),
  ('senior-economics', 'senior', '经济与决策', 'economics', '#4FD1C5', 6),
  ('senior-learning', 'senior', '学习与心理', 'learning', '#F472B6', 7),
  ('senior-tech', 'senior', '计算机与逻辑', 'tech', '#7C8CF8', 8),
  ('uni-math', 'university', '数学与统计', 'math', '#E6B450', 1),
  ('uni-physics', 'university', '物理与工程', 'physics', '#5B9CF6', 2),
  ('uni-biology', 'university', '生命科学', 'biology', '#4FCB8A', 3),
  ('uni-economics', 'university', '经济与管理', 'economics', '#F08A5D', 4),
  ('uni-cs', 'university', '计算机科学', 'tech', '#7C8CF8', 5),
  ('uni-psychology', 'university', '心理学', 'learning', '#F472B6', 6),
  ('voc-it', 'vocational', '信息技术', 'tech', '#5B9CF6', 1),
  ('voc-electrical', 'vocational', '电子电气', 'physics', '#E6B450', 2),
  ('voc-mechanical', 'vocational', '机械制造', 'physics', '#A78BFA', 3),
  ('voc-business', 'vocational', '财经商贸', 'economics', '#F08A5D', 4),
  ('voc-health', 'vocational', '健康护理', 'biology', '#4FCB8A', 5),
  ('voc-tourism', 'vocational', '旅游服务', 'earth', '#4FD1C5', 6);

insert into public.seed_points (id, cluster_id, card_id, title, summary, aliases, related_point_ids, constellation_name, level, recommended, sort_order) values
  ('junior-math-linear-system', 'junior-math', 'junior-math-linear-system', '二元一次方程组', '两个一次方程合在一起，通过消元把二元化为一元，就能求出两个未知数。', '["二元一次方程组","消元法","代入消元","加减消元"]'::jsonb, '[]'::jsonb, '', 'basic', true, 1),
  ('junior-math-inverse-proportion', 'junior-math', 'junior-math-inverse-proportion', '反比例函数', '两个变量的乘积不变，一个变大另一个就变小，这样的关系就是反比例函数。', '["反比例函数","反比例关系","反比例图象","反比例函数图象"]'::jsonb, '[]'::jsonb, '', 'basic', true, 2),
  ('junior-math-congruent-triangles', 'junior-math', 'junior-math-congruent-triangles', '全等三角形', '能够完全重合的两个三角形叫全等三角形，对应边、对应角分别相等。', '["全等三角形","三角形全等","全等判定","对应边与对应角"]'::jsonb, '["math-pythagorean"]'::jsonb, '几何证明', 'advanced', false, 3),
  ('math-pythagorean', 'junior-math', 'math-pythagorean', '勾股定理', '直角三角形两条直角边的平方和，恰好等于斜边的平方。', '["毕达哥拉斯定理","勾股弦"]'::jsonb, '["junior-math-congruent-triangles"]'::jsonb, '几何证明', 'basic', false, 4),
  ('junior-physics-density', 'junior-physics', 'junior-physics-density', '密度与物质鉴别', '单位体积某种物质的质量叫密度，它是鉴别物质、解释沉浮的重要依据。', '["密度与物质鉴别","物质的密度","质量与体积","密度测量"]'::jsonb, '["physics-newton-first"]'::jsonb, '质量与惯性', 'basic', true, 1),
  ('junior-physics-sound', 'junior-physics', 'junior-physics-sound', '声音的产生与传播', '物体振动发出声音，声音要靠介质以波的形式传播，真空里传不出去。', '["声音的产生与传播","声音的产生","声音的传播","声速与回声"]'::jsonb, '["physics-energy-conservation"]'::jsonb, '能量转化', 'basic', true, 2),
  ('junior-physics-series-parallel-circuits', 'junior-physics', 'junior-physics-series-parallel-circuits', '串联与并联电路', '串联电路只有一条电流路径，并联电路有多条，两种连接方式各有特点。', '["串联与并联电路","串联与并联","串并联电路","电路连接方式"]'::jsonb, '["physics-energy-conservation"]'::jsonb, '能量转化', 'advanced', false, 3),
  ('physics-newton-first', 'junior-physics', 'physics-newton-first', '牛顿第一定律', '物体所受合力为零时，会保持静止或匀速直线运动。', '["惯性定律","惯性"]'::jsonb, '["junior-physics-density"]'::jsonb, '质量与惯性', 'basic', false, 4),
  ('physics-energy-conservation', 'junior-physics', 'physics-energy-conservation', '能量守恒', '能量不会凭空产生或消失，只会在不同形式之间转化。', '["能量守恒定律"]'::jsonb, '["junior-physics-series-parallel-circuits","junior-physics-sound"]'::jsonb, '能量转化', 'basic', false, 5),
  ('junior-biology-cell-structure', 'junior-biology', 'junior-biology-cell-structure', '细胞的基本结构', '细胞是生物体的基本单位，细胞膜、细胞质和细胞核分工合作，完成生命活动。', '["细胞的基本结构","细胞膜与细胞核","细胞质与细胞器","动植物细胞结构"]'::jsonb, '["biology-cellular-respiration","biology-photosynthesis"]'::jsonb, '细胞与能量', 'basic', true, 1),
  ('junior-biology-blood-circulation', 'junior-biology', 'junior-biology-blood-circulation', '血液循环', '心脏推动血液在血管里循环流动，把氧气和养料送到全身，并带走废物。', '["血液循环","体循环与肺循环","心脏与血管","动脉血与静脉血"]'::jsonb, '[]'::jsonb, '', 'basic', true, 2),
  ('junior-biology-heredity-dominance', 'junior-biology', 'junior-biology-heredity-dominance', '基因的显性与隐性', '同一性状常由一对基因控制，显性与隐性基因的搭配影响表现出来的性状。', '["基因的显性与隐性","显性基因与隐性基因","孟德尔遗传实验","性状与相对性状"]'::jsonb, '[]'::jsonb, '', 'advanced', false, 3),
  ('biology-photosynthesis', 'junior-biology', 'biology-photosynthesis', '光合作用', '植物利用光能，把二氧化碳和水合成有机物并放出氧气。', '["光合作用"]'::jsonb, '["biology-cellular-respiration","junior-biology-cell-structure"]'::jsonb, '细胞与能量', 'basic', false, 4),
  ('biology-cellular-respiration', 'junior-biology', 'biology-cellular-respiration', '细胞呼吸', '细胞把有机物氧化分解，释放能量并制造通用的能量货币。', '["细胞呼吸"]'::jsonb, '["biology-photosynthesis","junior-biology-cell-structure"]'::jsonb, '细胞与能量', 'basic', false, 5),
  ('junior-chemistry-physical-chemical-change', 'junior-chemistry', 'junior-chemistry-physical-chemical-change', '物理变化与化学变化', '没有生成新物质的变化叫物理变化，生成了新物质的变化叫化学变化。', '["物理变化与化学变化","物理变化","化学变化","化学变化的特征"]'::jsonb, '["junior-chemistry-conservation-of-mass"]'::jsonb, '变化与守恒', 'basic', true, 1),
  ('junior-chemistry-solution', 'junior-chemistry', 'junior-chemistry-solution', '溶解与溶液', '一种物质分散到另一种物质里形成均一、稳定的混合物，这就是溶液。', '["溶解与溶液","溶解现象","溶质与溶剂","饱和溶液"]'::jsonb, '["chemistry-acid-base"]'::jsonb, '溶液与酸碱', 'basic', true, 2),
  ('junior-chemistry-conservation-of-mass', 'junior-chemistry', 'junior-chemistry-conservation-of-mass', '质量守恒定律', '参加化学反应的各物质质量总和，等于反应后生成的各物质质量总和。', '["质量守恒定律","质量守恒","化学反应中的质量关系"]'::jsonb, '["chemistry-atomic-structure","junior-chemistry-physical-chemical-change"]'::jsonb, '变化与守恒', 'advanced', false, 3),
  ('chemistry-atomic-structure', 'junior-chemistry', 'chemistry-atomic-structure', '原子结构', '原子由原子核和核外电子组成，元素的区别在于质子数。', '["原子结构"]'::jsonb, '["junior-chemistry-conservation-of-mass"]'::jsonb, '变化与守恒', 'basic', false, 4),
  ('chemistry-acid-base', 'junior-chemistry', 'chemistry-acid-base', '酸碱中和', '酸和碱相遇生成盐和水，本质是氢离子与氢氧根离子结合。', '["酸碱中和","中和反应"]'::jsonb, '["junior-chemistry-solution"]'::jsonb, '溶液与酸碱', 'basic', false, 5),
  ('junior-earth-day-night-time-zones', 'junior-earth', 'junior-earth-day-night-time-zones', '昼夜交替与时区', '地球自西向东自转带来昼夜交替；不同经度时刻不同，于是划分了时区。', '["昼夜交替与时区","昼夜交替","地球自转","时区与日界线"]'::jsonb, '["earth-seasons"]'::jsonb, '地球与太阳系', 'basic', true, 1),
  ('junior-earth-weather-climate', 'junior-earth', 'junior-earth-weather-climate', '天气与气候', '天气是短时间的大气状况，气候是多年平均；预报依据观测和数值计算作出。', '["天气与气候","天气预报","气温与降水","天气与气候的区别"]'::jsonb, '["earth-water-cycle"]'::jsonb, '天气与水循环', 'basic', true, 2),
  ('junior-earth-solar-system', 'junior-earth', 'junior-earth-solar-system', '太阳系与八大行星', '太阳是太阳系的中心天体，八大行星沿轨道绕它运行，地球只是其中一颗。', '["太阳系与八大行星","八大行星","太阳系的结构","行星与卫星"]'::jsonb, '["earth-seasons"]'::jsonb, '地球与太阳系', 'advanced', false, 3),
  ('earth-moon-phases', 'junior-earth', 'earth-moon-phases', '月相', '月亮本身不发光，月相变化源于我们观看受光半球的角度不同。', '["月相变化","月相"]'::jsonb, '[]'::jsonb, '', 'basic', false, 4),
  ('earth-seasons', 'junior-earth', 'earth-seasons', '四季成因', '四季更替主要因为地轴倾斜，使阳光直射点南北移动。', '["四季成因"]'::jsonb, '["junior-earth-day-night-time-zones","junior-earth-solar-system"]'::jsonb, '地球与太阳系', 'basic', false, 5),
  ('earth-water-cycle', 'junior-earth', 'earth-water-cycle', '水循环', '水在海洋、大气和陆地之间循环，太阳能和重力驱动着它。', '["水循环"]'::jsonb, '["junior-earth-weather-climate"]'::jsonb, '天气与水循环', 'basic', false, 6),
  ('earth-plate-tectonics', 'junior-earth', 'earth-plate-tectonics', '板块运动', '岩石圈分为若干板块，它们的相对运动塑造了地震、山脉和大陆。', '["板块构造","板块运动"]'::jsonb, '[]'::jsonb, '', 'basic', false, 7),
  ('junior-economics-budget', 'junior-economics', 'junior-economics-budget', '收支与预算', '把收入和支出摊开来安排就是预算，它帮我们把有限的钱花在更需要的地方。', '["收支与预算","零花钱管理","收支预算","记账与储蓄"]'::jsonb, '["junior-economics-advertising","junior-economics-risk-insurance"]'::jsonb, '个人理财', 'basic', true, 1),
  ('junior-economics-advertising', 'junior-economics', 'junior-economics-advertising', '广告与消费决策', '广告用画面、口号和明星增强劝说力，买东西前要想清楚自己是否真的需要。', '["广告与消费决策","广告的劝说","消费决策","广告与消费"]'::jsonb, '["junior-economics-budget"]'::jsonb, '个人理财', 'basic', true, 2),
  ('junior-economics-risk-insurance', 'junior-economics', 'junior-economics-risk-insurance', '风险与保险', '生活中有意外和损失的可能，保险把风险分摊给许多人，帮个人渡过难关。', '["风险与保险","保险的作用","风险分担","保险与风险管理"]'::jsonb, '["junior-economics-budget"]'::jsonb, '个人理财', 'advanced', false, 3),
  ('junior-learning-sleep-memory', 'junior-learning', 'junior-learning-sleep-memory', '睡眠与记忆', '睡眠不是浪费时间，它帮助大脑整理和巩固白天学到的内容，也恢复注意力。', '["睡眠与记忆","睡眠与学习","睡眠巩固记忆","作息与记忆"]'::jsonb, '["junior-learning-metacognition"]'::jsonb, '学会学习', 'basic', true, 1),
  ('junior-learning-growth-mindset', 'junior-learning', 'junior-learning-growth-mindset', '成长型思维', '相信能力能通过练习和策略提升，遇挫更愿意找方法坚持，这就是成长型思维。', '["成长型思维","成长型心态","固定型与成长型思维"]'::jsonb, '["junior-learning-metacognition"]'::jsonb, '学会学习', 'basic', true, 2),
  ('junior-learning-metacognition', 'junior-learning', 'junior-learning-metacognition', '元认知与自我检查', '元认知是对自己思考的觉察与调控，会计划、监控和反思，学习才更有方向。', '["元认知与自我检查","自我监控学习","学习计划与反思","学习中的自我检查"]'::jsonb, '["junior-learning-growth-mindset","junior-learning-sleep-memory"]'::jsonb, '学会学习', 'advanced', false, 3),
  ('junior-tech-internet-ip', 'junior-tech', 'junior-tech-internet-ip', '互联网与IP地址', '互联网连接全球网络，数据被切成数据包，靠IP地址和路由器找到目的地。', '["互联网与IP地址","IP地址与域名","数据包传输","互联网的传输原理"]'::jsonb, '["junior-tech-password-security"]'::jsonb, '网络与安全', 'basic', true, 1),
  ('junior-tech-variable-assignment', 'junior-tech', 'junior-tech-variable-assignment', '变量与赋值', '变量是存放数据的命名容器，赋值把右边的值存进去；程序由此一步步处理数据。', '["变量与赋值","赋值语句","程序中的变量"]'::jsonb, '[]'::jsonb, '', 'basic', true, 2),
  ('junior-tech-password-security', 'junior-tech', 'junior-tech-password-security', '密码与信息安全', '密码是账号的第一道防线，加密让信息被截获后也难以读懂；安全习惯同样重要。', '["密码与信息安全","加密与解密","账户安全","密码安全"]'::jsonb, '["junior-tech-internet-ip"]'::jsonb, '网络与安全', 'advanced', false, 3),
  ('senior-math-trig-periodic', 'senior-math', 'senior-math-trig-periodic', '三角函数的周期', '正弦、余弦函数随角度增大重复取值，周期刻画这种规律，也决定了图象的形状。', '["三角函数周期性","正弦函数与余弦函数","三角函数图象","正弦型函数"]'::jsonb, '["senior-math-derivative-rate"]'::jsonb, '周期与变化率', 'basic', true, 1),
  ('senior-math-vector-decomposition', 'senior-math', 'senior-math-vector-decomposition', '平面向量的分解', '选定两个不共线的向量作基底，平面内任一向量都能唯一表示为它们的线性组合。', '["平面向量基本定理","向量的正交分解","向量分解"]'::jsonb, '[]'::jsonb, '', 'basic', true, 2),
  ('senior-math-derivative-rate', 'senior-math', 'senior-math-derivative-rate', '导数与瞬时变化率', '导数刻画函数在某一点的瞬时变化率，也是切线的斜率，可用来判断增减快慢。', '["导数概念","瞬时变化率","导数与切线斜率"]'::jsonb, '["senior-math-trig-periodic"]'::jsonb, '周期与变化率', 'advanced', false, 3),
  ('math-law-of-large-numbers', 'senior-math', 'math-law-of-large-numbers', '大数定律', '试验次数越多，事件发生的频率就越接近它的理论概率。', '["大数定律"]'::jsonb, '[]'::jsonb, '', 'advanced', false, 4),
  ('senior-physics-newton-second', 'senior-physics', 'senior-physics-newton-second', '牛顿第二定律', '物体加速度的大小与合外力成正比、与质量成反比，方向与合外力相同。', '["力与加速度","牛顿第二运动定律","合外力与加速度","F=ma"]'::jsonb, '["senior-physics-momentum-conservation"]'::jsonb, '力与动量', 'basic', true, 1),
  ('senior-physics-electric-field-potential', 'senior-physics', 'senior-physics-electric-field-potential', '电场与电势', '电荷周围存在电场；电场力做功与路径无关，可用电势描述电场的能量性质。', '["电场强度","电势差","电场力与电势能","电场线与等势面"]'::jsonb, '["physics-electromagnetic-induction"]'::jsonb, '电磁与波', 'basic', true, 2),
  ('senior-physics-momentum-conservation', 'senior-physics', 'senior-physics-momentum-conservation', '动量守恒', '系统不受外力或合外力为零时，总动量保持不变；碰撞与爆炸常可用它来求解。', '["动量守恒定律","动量与冲量","系统动量守恒","碰撞中的动量"]'::jsonb, '["senior-physics-newton-second"]'::jsonb, '力与动量', 'advanced', false, 3),
  ('physics-electromagnetic-induction', 'senior-physics', 'physics-electromagnetic-induction', '电磁感应', '变化的磁场会在闭合回路中激起电流，发电机和无线充电都源于此。', '["电磁感应"]'::jsonb, '["physics-wave-frequency","senior-physics-electric-field-potential"]'::jsonb, '电磁与波', 'advanced', false, 4),
  ('physics-wave-frequency', 'senior-physics', 'physics-wave-frequency', '波与频率', '波把振动和能量传出去，频率决定它每秒起伏多少次。', '["波的频率","频率"]'::jsonb, '["physics-electromagnetic-induction"]'::jsonb, '电磁与波', 'basic', false, 5),
  ('senior-biology-membrane-transport', 'senior-biology', 'senior-biology-membrane-transport', '细胞膜与物质运输', '细胞膜以磷脂双分子层为骨架，不同物质进出细胞的方式与能量需求各不相同。', '["物质跨膜运输","主动运输","被动运输","细胞膜的选择透过性"]'::jsonb, '[]'::jsonb, '', 'basic', true, 1),
  ('senior-biology-segregation-law', 'senior-biology', 'senior-biology-segregation-law', '基因的分离定律', '一对等位基因在形成配子时彼此分开，分别进入不同配子，这就是分离定律。', '["分离定律","孟德尔分离定律","等位基因的分离","一对相对性状的杂交实验"]'::jsonb, '["biology-dna-gene","biology-natural-selection"]'::jsonb, '遗传与进化', 'basic', true, 2),
  ('senior-biology-energy-flow', 'senior-biology', 'senior-biology-energy-flow', '生态系统的能量流动', '能量沿食物链逐级传递，每一级都有大量散失，只有一小部分流到下一营养级。', '["能量流动","能量金字塔","营养级","能量流动与物质循环"]'::jsonb, '[]'::jsonb, '', 'advanced', false, 3),
  ('biology-dna-gene', 'senior-biology', 'biology-dna-gene', 'DNA 与基因', 'DNA 像一本说明书，基因是其中能指导合成蛋白质的段落。', '["DNA 与基因","DNA","基因"]'::jsonb, '["biology-natural-selection","senior-biology-segregation-law"]'::jsonb, '遗传与进化', 'basic', false, 4),
  ('biology-natural-selection', 'senior-biology', 'biology-natural-selection', '自然选择', '适应环境的个体留下更多后代，有利的变异便在种群中增多。', '["自然选择"]'::jsonb, '["biology-dna-gene","senior-biology-segregation-law"]'::jsonb, '遗传与进化', 'basic', false, 5),
  ('senior-chemistry-reaction-rate', 'senior-chemistry', 'senior-chemistry-reaction-rate', '化学反应速率', '化学反应速率用单位时间内浓度的变化表示，受到浓度、温度和催化剂的影响。', '["反应速率","化学反应速率的表示","影响反应速率的因素"]'::jsonb, '["senior-chemistry-equilibrium"]'::jsonb, '速率与平衡', 'basic', true, 1),
  ('senior-chemistry-redox', 'senior-chemistry', 'senior-chemistry-redox', '氧化还原反应', '反应中有电子转移或化合价升降的，就是氧化还原反应；氧化与还原同时发生。', '["氧化还原","电子转移","化合价升降与氧化还原","氧化剂与还原剂"]'::jsonb, '["chemistry-chemical-bond","chemistry-periodic-law"]'::jsonb, '电子与成键', 'basic', true, 2),
  ('senior-chemistry-equilibrium', 'senior-chemistry', 'senior-chemistry-equilibrium', '化学平衡与平衡移动', '可逆反应达到平衡时正逆速率相等、浓度不变；改变条件会让平衡发生移动。', '["化学平衡移动","勒夏特列原理","平衡移动原理","可逆反应与化学平衡"]'::jsonb, '["senior-chemistry-reaction-rate"]'::jsonb, '速率与平衡', 'advanced', false, 3),
  ('chemistry-chemical-bond', 'senior-chemistry', 'chemistry-chemical-bond', '化学键', '原子通过得失或共享电子结合，形成离子键、共价键和金属键。', '["化学键"]'::jsonb, '["chemistry-periodic-law","senior-chemistry-redox"]'::jsonb, '电子与成键', 'basic', false, 4),
  ('chemistry-periodic-law', 'senior-chemistry', 'chemistry-periodic-law', '元素周期律', '元素性质随质子数递增呈周期性变化，周期表是它的地图。', '["元素周期律","元素周期表"]'::jsonb, '["chemistry-chemical-bond","senior-chemistry-redox"]'::jsonb, '电子与成键', 'advanced', false, 5),
  ('senior-earth-kepler-laws', 'senior-earth', 'senior-earth-kepler-laws', '开普勒行星运动定律', '行星绕太阳沿椭圆轨道运行，遵循开普勒三定律，成为万有引力定律的基石。', '["行星运动规律","开普勒定律","太阳系与行星运动","开普勒三定律"]'::jsonb, '[]'::jsonb, '', 'basic', true, 1),
  ('senior-earth-rock-cycle', 'senior-earth', 'senior-earth-rock-cycle', '岩石循环', '岩浆、沉积物和变质岩不断相互转化，构成岩石循环，也记录着地表环境的变化。', '["岩石圈物质循环","三大类岩石","岩浆岩沉积岩变质岩","岩石的转化"]'::jsonb, '["senior-earth-atmospheric-circulation"]'::jsonb, '岩石与气候', 'basic', true, 2),
  ('senior-earth-atmospheric-circulation', 'senior-earth', 'senior-earth-atmospheric-circulation', '大气环流与气候', '冷热不均与地球自转共同驱动三圈环流，形成气压带和风带，进而影响各地气候。', '["大气环流","三圈环流","气压带与风带","大气环流与气候带"]'::jsonb, '["senior-earth-rock-cycle"]'::jsonb, '岩石与气候', 'advanced', false, 3),
  ('senior-economics-price-elasticity', 'senior-economics', 'senior-economics-price-elasticity', '需求价格弹性', '需求价格弹性衡量需求量对价格变化的敏感度，也决定涨价能否增加总收益。', '["价格弹性","需求弹性","需求的价格弹性","弹性与总收益"]'::jsonb, '[]'::jsonb, '', 'basic', true, 1),
  ('senior-economics-externalities-public-goods', 'senior-economics', 'senior-economics-externalities-public-goods', '外部性与公共物品', '活动带给旁观者未计入价格的好处或代价，叫外部性；公共物品常面临搭便车。', '["外部性","公共物品","搭便车问题","正外部性与负外部性"]'::jsonb, '["senior-economics-game-theory"]'::jsonb, '外部性与博弈', 'basic', true, 2),
  ('senior-economics-game-theory', 'senior-economics', 'senior-economics-game-theory', '博弈与纳什均衡', '每个人选择时都要考虑他人，纳什均衡指无人愿意单方面改变策略的局面。', '["博弈论入门","纳什均衡","囚徒困境","策略博弈"]'::jsonb, '["senior-economics-externalities-public-goods"]'::jsonb, '外部性与博弈', 'advanced', false, 3),
  ('senior-learning-memory-strategies', 'senior-learning', 'senior-learning-memory-strategies', '记忆策略与精细加工', '新知识只有经过有意义的加工，与已有经验建立联系，才更容易被记住和提取。', '["精细加工","记忆策略","组织与编码","生成效应"]'::jsonb, '["learning-forgetting-curve","learning-spaced-repetition"]'::jsonb, '记忆与复习', 'basic', true, 1),
  ('senior-learning-focus-attention', 'senior-learning', 'senior-learning-focus-attention', '专注与注意控制', '专注是有选择地投入注意并抑制干扰；减少切换、设计环境，比单靠意志更有效。', '["注意力管理","深度专注","注意控制","注意力恢复"]'::jsonb, '["learning-deliberate-practice","senior-learning-stress-performance"]'::jsonb, '专注与练习', 'basic', true, 2),
  ('senior-learning-stress-performance', 'senior-learning', 'senior-learning-stress-performance', '压力与学习表现', '压力并非越低越好：唤醒水平适中时表现通常最佳，过高或过低都会影响发挥。', '["考试焦虑","压力管理","唤醒水平与表现","耶克斯-多德森定律"]'::jsonb, '["senior-learning-focus-attention"]'::jsonb, '专注与练习', 'advanced', false, 3),
  ('learning-forgetting-curve', 'senior-learning', 'learning-forgetting-curve', '遗忘曲线', '学过的内容会先快后慢地淡忘，及时复习能明显减缓遗忘。', '["艾宾浩斯遗忘曲线","遗忘曲线"]'::jsonb, '["learning-spaced-repetition","senior-learning-memory-strategies"]'::jsonb, '记忆与复习', 'basic', false, 4),
  ('learning-spaced-repetition', 'senior-learning', 'learning-spaced-repetition', '间隔重复', '把复习分散到逐渐拉长的时间间隔里，比集中突击记得更久。', '["间隔重复","间隔效应"]'::jsonb, '["learning-forgetting-curve","senior-learning-memory-strategies"]'::jsonb, '记忆与复习', 'basic', false, 5),
  ('learning-deliberate-practice', 'senior-learning', 'learning-deliberate-practice', '刻意练习', '没有目标的重复只是熟练，刻意练习要有明确目标、反馈和针对性。', '["刻意练习"]'::jsonb, '["senior-learning-focus-attention"]'::jsonb, '专注与练习', 'basic', false, 6),
  ('senior-tech-network-layers', 'senior-tech', 'senior-tech-network-layers', '计算机网络的分层', '网络通信分成多层，每层专注一类任务，依靠协议协作，让复杂系统实现分工。', '["网络分层模型","TCP/IP 分层","OSI 参考模型","协议分层"]'::jsonb, '[]'::jsonb, '', 'basic', true, 1),
  ('senior-tech-recursion-enumeration', 'senior-tech', 'senior-tech-recursion-enumeration', '枚举与递归', '枚举逐一检验所有可能，递归把问题化为同类小问题，二者都是常见的算法思路。', '["递归算法","枚举算法","递推与递归","分治思想"]'::jsonb, '[]'::jsonb, '', 'basic', true, 2),
  ('senior-tech-propositional-logic', 'senior-tech', 'senior-tech-propositional-logic', '命题逻辑与真值表', '用与或非等联结词组合命题，真值表列出各种真假情况，可检验推理是否有效。', '["命题逻辑","真值表","复合命题","逻辑联结词"]'::jsonb, '["tech-logical-fallacies","tech-syllogism"]'::jsonb, '逻辑与论证', 'advanced', false, 3),
  ('tech-syllogism', 'senior-tech', 'tech-syllogism', '三段论', '从两个前提出发得出结论，形式有效且前提为真，结论才可靠。', '["三段论"]'::jsonb, '["senior-tech-propositional-logic","tech-logical-fallacies"]'::jsonb, '逻辑与论证', 'advanced', false, 4),
  ('tech-logical-fallacies', 'senior-tech', 'tech-logical-fallacies', '常见逻辑谬误', '识别诉诸人身、以偏概全等常见谬误，帮我们看清论证里的漏洞。', '["逻辑谬误","常见逻辑谬误"]'::jsonb, '["senior-tech-propositional-logic","tech-syllogism"]'::jsonb, '逻辑与论证', 'basic', false, 5),
  ('uni-math-limits-continuity', 'uni-math', 'uni-math-limits-continuity', '极限与连续', '用「无限趋近」描述函数的变化趋势，并由此理解连续与近似计算。', '["极限与连续","函数极限","连续函数","极限的概念","数列极限"]'::jsonb, '["uni-math-derivative-optimization"]'::jsonb, '变化与增长', 'basic', true, 1),
  ('uni-math-derivative-optimization', 'uni-math', 'uni-math-derivative-optimization', '导数与优化', '用导数刻画瞬时变化率，并通过驻点与端点比较求函数的最优值。', '["导数与优化","导数应用","函数极值","最优化基础"]'::jsonb, '["math-compound-interest","uni-math-limits-continuity"]'::jsonb, '变化与增长', 'basic', true, 2),
  ('uni-math-matrix-transformation', 'uni-math', 'uni-math-matrix-transformation', '矩阵与线性变换', '用矩阵统一表示线性变换与方程组，并借特征值把握变换的不变方向。', '["矩阵与线性变换","线性变换","矩阵运算","线性方程组","特征向量"]'::jsonb, '[]'::jsonb, '', 'basic', false, 3),
  ('uni-math-hypothesis-testing', 'uni-math', 'uni-math-hypothesis-testing', '假设检验', '先设原假设，再用样本数据判断它是否与观测矛盾的一套统计程序。', '["假设检验","显著性检验","原假设与备择假设","显著性水平","两类错误"]'::jsonb, '["math-bayes"]'::jsonb, '统计推断', 'advanced', false, 4),
  ('math-bayes', 'uni-math', 'math-bayes', '贝叶斯定理', '新证据出现后，原来的判断该改多少？贝叶斯定理给出一种算法。', '["贝叶斯公式","贝叶斯定理","贝叶斯"]'::jsonb, '["uni-math-hypothesis-testing"]'::jsonb, '统计推断', 'advanced', false, 5),
  ('math-compound-interest', 'uni-math', 'math-compound-interest', '复利与指数增长', '利息也会生利息，这就是复利；它的力量来自持续的时间。', '["复利","复利与指数增长"]'::jsonb, '["uni-math-derivative-optimization"]'::jsonb, '变化与增长', 'basic', false, 6),
  ('uni-physics-kinematics-dynamics', 'uni-physics', 'uni-physics-kinematics-dynamics', '运动学与动力学', '用位置、速度、加速度描述运动，再由牛顿定律分析物体受力后的运动。', '["运动学与动力学","质点运动学","质点动力学","动力学基础"]'::jsonb, '["uni-physics-stress-strain"]'::jsonb, '受力与形变', 'basic', true, 1),
  ('uni-physics-circuit-analysis', 'uni-physics', 'uni-physics-circuit-analysis', '电路分析', '围绕电流、电压与功率，用基尔霍夫定律和等效化简分析电路。', '["电路分析","电路分析基础","基尔霍夫定律","直流电路","等效电阻"]'::jsonb, '[]'::jsonb, '', 'basic', true, 2),
  ('uni-physics-stress-strain', 'uni-physics', 'uni-physics-stress-strain', '应力与应变', '描述材料内部受力与变形的两个基本量，并用弹性模量联系起来。', '["应力与应变","材料力学基础","应力应变","弹性模量","拉伸与压缩"]'::jsonb, '["uni-physics-kinematics-dynamics"]'::jsonb, '受力与形变', 'basic', false, 3),
  ('uni-physics-thermodynamics-entropy', 'uni-physics', 'uni-physics-thermodynamics-entropy', '热力学与熵', '以能量守恒与熵增两条定律，解释热、功与自发过程的方向。', '["热力学与熵","热力学定律","热力学第二定律","熵增原理","热机效率"]'::jsonb, '[]'::jsonb, '', 'advanced', false, 4),
  ('uni-biology-immune-response-vaccines', 'uni-biology', 'uni-biology-immune-response-vaccines', '免疫应答与疫苗', '免疫系统识别抗原、清除病原体并留下记忆的过程，以及疫苗的原理。', '["免疫应答与疫苗","免疫应答","适应性免疫","抗原与抗体","疫苗原理"]'::jsonb, '[]'::jsonb, '', 'basic', true, 1),
  ('uni-biology-ecosystem-energy-flow', 'uni-biology', 'uni-biology-ecosystem-energy-flow', '生态系统与能量流动', '能量沿食物链逐级传递并大量耗散，生态系统因此形成营养级结构。', '["生态系统与能量流动","能量流动与营养级","营养级","能量金字塔","能量流动"]'::jsonb, '[]'::jsonb, '', 'basic', true, 2),
  ('uni-biology-gene-expression', 'uni-biology', 'uni-biology-gene-expression', '基因表达调控', '细胞决定何时、何地、表达多少基因的机制，使同一基因组产生不同细胞。', '["基因表达调控","基因调控","转录调控","操纵子","表观遗传"]'::jsonb, '["uni-biology-cell-signaling"]'::jsonb, '信号与调控', 'advanced', false, 3),
  ('uni-biology-cell-signaling', 'uni-biology', 'uni-biology-cell-signaling', '细胞信号转导', '细胞把外部信号经受体与胞内级联反应转换为特定生物学效应的过程。', '["细胞信号转导","信号转导","受体与第二信使","信号级联","细胞信号通路"]'::jsonb, '["uni-biology-gene-expression"]'::jsonb, '信号与调控', 'advanced', false, 4),
  ('uni-economics-market-structure', 'uni-economics', 'uni-economics-market-structure', '市场结构', '按竞争程度划分的市场类型，决定企业的定价空间、利润与市场效率。', '["市场结构","完全竞争市场","垄断与寡头","市场势力"]'::jsonb, '["economics-supply-demand","uni-economics-game-theory"]'::jsonb, '市场与博弈', 'basic', true, 1),
  ('uni-economics-game-theory', 'uni-economics', 'uni-economics-game-theory', '博弈论基础', '研究多个决策者策略互动的数学工具，核心是预测均衡与解释合作困境。', '["博弈论基础","博弈论","纳什均衡","囚徒困境","非合作博弈"]'::jsonb, '["uni-economics-market-structure"]'::jsonb, '市场与博弈', 'basic', true, 2),
  ('uni-economics-accounting-bookkeeping', 'uni-economics', 'uni-economics-accounting-bookkeeping', '会计基础与复式记账', '以会计恒等式为骨架，用借贷记账记录业务并汇总成财务报表。', '["会计基础与复式记账","复式记账","借贷记账法","会计恒等式","财务报表"]'::jsonb, '["uni-economics-corporate-finance"]'::jsonb, '财务与投资', 'basic', false, 3),
  ('uni-economics-corporate-finance', 'uni-economics', 'uni-economics-corporate-finance', '公司金融基础', '研究企业如何筹资、投资与分配利润，以净现值和资本成本为决策尺度。', '["公司金融基础","公司金融","资本预算","净现值","资本结构"]'::jsonb, '["economics-opportunity-cost","uni-economics-accounting-bookkeeping"]'::jsonb, '财务与投资', 'advanced', false, 4),
  ('economics-opportunity-cost', 'uni-economics', 'economics-opportunity-cost', '机会成本', '选择一件事的代价，是放弃的其他选项中最有价值的那一个。', '["机会成本"]'::jsonb, '["uni-economics-corporate-finance"]'::jsonb, '财务与投资', 'basic', false, 5),
  ('economics-supply-demand', 'uni-economics', 'economics-supply-demand', '供需关系', '价格由供给和需求共同决定，涨价与降价又在反过来调节它们。', '["供需关系","供求关系"]'::jsonb, '["uni-economics-market-structure"]'::jsonb, '市场与博弈', 'basic', false, 6),
  ('economics-marginal-utility', 'uni-economics', 'economics-marginal-utility', '边际效用', '每多得到一件，带来的满足感往往递减，这就是边际效用递减。', '["边际效用"]'::jsonb, '[]'::jsonb, '', 'advanced', false, 7),
  ('economics-inflation', 'uni-economics', 'economics-inflation', '通胀与购买力', '物价持续上涨，同样多的钱能买到的东西变少，购买力随之下降。', '["通胀与购买力","通货膨胀","通胀"]'::jsonb, '[]'::jsonb, '', 'basic', false, 8),
  ('uni-cs-data-structures', 'uni-cs', 'uni-cs-data-structures', '数据结构基础', '选择数据的组织与存储方式，使查找、插入、删除等操作更高效。', '["数据结构基础","数据结构","线性表","栈与队列","哈希表"]'::jsonb, '["tech-algorithm-complexity"]'::jsonb, '结构与复杂度', 'basic', true, 1),
  ('uni-cs-computer-networks', 'uni-cs', 'uni-cs-computer-networks', '计算机网络基础', '用分层协议把数据从一台主机送到另一台主机，实现可靠通信与互联。', '["计算机网络基础","计算机网络","网络分层协议","TCP/IP 协议栈","分组交换"]'::jsonb, '[]'::jsonb, '', 'basic', true, 2),
  ('uni-cs-operating-systems', 'uni-cs', 'uni-cs-operating-systems', '操作系统原理', '操作系统管理处理器、内存与外存，为程序提供进程、虚拟内存与文件等抽象。', '["操作系统原理","操作系统","进程管理","虚拟内存","文件系统"]'::jsonb, '[]'::jsonb, '', 'advanced', false, 3),
  ('uni-cs-machine-learning', 'uni-cs', 'uni-cs-machine-learning', '机器学习入门', '从数据中学习规律并用于预测，关键是泛化能力与对过拟合的防范。', '["机器学习入门","机器学习","监督学习","过拟合","泛化能力"]'::jsonb, '[]'::jsonb, '', 'advanced', false, 4),
  ('tech-algorithm-complexity', 'uni-cs', 'tech-algorithm-complexity', '算法复杂度', '输入越大，算法耗时如何增长？大 O 记号比较的是增长趋势。', '["算法复杂度","时间复杂度","大O"]'::jsonb, '["uni-cs-data-structures"]'::jsonb, '结构与复杂度', 'advanced', false, 5),
  ('uni-psychology-attention-perception', 'uni-psychology', 'uni-psychology-attention-perception', '注意与知觉', '注意筛选有限信息，知觉再把感觉输入组织成有意义的对象与场景。', '["注意与知觉","选择性注意","自上而下加工","知觉恒常性","注意分配"]'::jsonb, '["learning-cognitive-load"]'::jsonb, '注意与负荷', 'basic', true, 1),
  ('uni-psychology-cognitive-development', 'uni-psychology', 'uni-psychology-cognitive-development', '认知发展理论', '皮亚杰用图式、同化与顺应解释儿童认知结构如何在适应中逐步升级。', '["认知发展理论","皮亚杰认知发展","认知发展阶段","图式与同化","同化与顺应"]'::jsonb, '[]'::jsonb, '', 'basic', true, 2),
  ('uni-psychology-social-influence', 'uni-psychology', 'uni-psychology-social-influence', '社会影响与从众', '个体在真实或想象的群体压力下，改变判断、态度与行为的社会心理过程。', '["社会影响与从众","从众行为","社会影响","阿希从众实验","服从实验"]'::jsonb, '["uni-psychology-research-methods"]'::jsonb, '社会心理实验', 'basic', false, 3),
  ('uni-psychology-research-methods', 'uni-psychology', 'uni-psychology-research-methods', '心理学研究方法', '用实验、相关与观察等方法收集证据，并以信度、效度和伦理审查约束结论。', '["心理学研究方法","实验设计","操作定义","信度与效度","相关研究"]'::jsonb, '["uni-psychology-social-influence"]'::jsonb, '社会心理实验', 'advanced', false, 4),
  ('learning-cognitive-load', 'uni-psychology', 'learning-cognitive-load', '认知负荷', '工作记忆容量有限，学习材料的设计要减少无关负担、聚焦核心。', '["认知负荷"]'::jsonb, '["uni-psychology-attention-perception"]'::jsonb, '注意与负荷', 'advanced', false, 5),
  ('voc-it-pivot-table', 'voc-it', 'voc-it-pivot-table', '数据透视表', '用拖拽字段的方式快速汇总大量表格数据，是办公场景中常用的分析工具。', '["数据透视","数据透视分析","透视表","Excel 数据透视表"]'::jsonb, '["voc-it-database-query"]'::jsonb, '查询与汇总', 'basic', true, 1),
  ('voc-it-wireless-network', 'voc-it', 'voc-it-wireless-network', '无线网络配置', '从登录管理页面到设置密码与加密方式，让无线网络稳定又安全。', '["WiFi 设置","无线网络设置","无线路由器设置","WiFi 配置"]'::jsonb, '[]'::jsonb, '', 'basic', true, 2),
  ('voc-it-database-query', 'voc-it', 'voc-it-database-query', '数据库查询', '用查询语句从数据表中筛选、排序并关联出需要的信息，是数据岗位的基本功。', '["数据表查询","多表关联查询","SQL 语句编写","SQL 查询"]'::jsonb, '["voc-it-pivot-table"]'::jsonb, '查询与汇总', 'advanced', false, 3),
  ('voc-it-program-flow', 'voc-it', 'voc-it-program-flow', '程序流程设计', '用流程图梳理顺序、分支和循环，把工作步骤变成计算机能执行的程序。', '["程序流程图","算法流程","程序控制结构","流程图"]'::jsonb, '[]'::jsonb, '', 'advanced', false, 4),
  ('tech-binary', 'voc-it', 'tech-binary', '二进制', '只用零和一计数，每一位代表二的幂，这就是计算机的语言。', '["二进制"]'::jsonb, '[]'::jsonb, '', 'basic', false, 5),
  ('voc-electrical-safety', 'voc-electrical', 'voc-electrical-safety', '安全用电与触电急救', '认识触电的危险，掌握接地、漏电保护与触电急救，养成安全用电习惯。', '["触电防护","用电安全","触电急救","安全用电","安全用电常识"]'::jsonb, '["voc-electrical-multimeter"]'::jsonb, '用电安全检测', 'basic', true, 1),
  ('voc-electrical-multimeter', 'voc-electrical', 'voc-electrical-multimeter', '万用表使用', '用万用表测量电压、电流和电阻，关键是选对档位并正确连接表笔。', '["万用表测量","数字万用表使用","万用表档位选择","万用表"]'::jsonb, '["voc-electrical-safety"]'::jsonb, '用电安全检测', 'basic', true, 2),
  ('voc-electrical-motor-control', 'voc-electrical', 'voc-electrical-motor-control', '电动机正反转控制', '了解三相异步电动机的转动原理，掌握接触器控制正反转的实用方法。', '["电动机正反转","正反转控制电路","接触器互锁控制","三相异步电动机","三相异步电机"]'::jsonb, '["voc-electrical-sensors"]'::jsonb, '电机与传感', 'advanced', false, 3),
  ('voc-electrical-sensors', 'voc-electrical', 'voc-electrical-sensors', '传感器应用', '让设备感知温度、位置和光线，传感器是自动化控制中不可缺少的“感官”。', '["传感器检测","接近开关应用","光电传感器","接近开关"]'::jsonb, '["voc-electrical-motor-control"]'::jsonb, '电机与传感', 'advanced', false, 4),
  ('voc-mechanical-three-view', 'voc-mechanical', 'voc-mechanical-three-view', '三视图识读', '从主视图、俯视图和左视图读懂零件的形状，是按图加工的第一步。', '["识读三视图","机械图样识读","零件三视图","三视图"]'::jsonb, '["voc-mechanical-turning"]'::jsonb, '制图与加工', 'basic', true, 1),
  ('voc-mechanical-metals', 'voc-mechanical', 'voc-mechanical-metals', '常用金属材料', '认识碳钢、合金钢、铸铁和有色金属的特点，按零件用途选对材料。', '["钢铁材料","金属材料选用","碳钢与铸铁","金属材料"]'::jsonb, '[]'::jsonb, '', 'basic', true, 2),
  ('voc-mechanical-tolerance', 'voc-mechanical', 'voc-mechanical-tolerance', '公差配合与检测', '零件不可能做到绝对精确，公差规定允许的误差，配合决定孔与轴松紧。', '["尺寸公差","配合类型","公差检测","公差与配合","公差配合"]'::jsonb, '["voc-mechanical-turning"]'::jsonb, '制图与加工', 'advanced', false, 3),
  ('voc-mechanical-turning', 'voc-mechanical', 'voc-mechanical-turning', '车削加工基础', '在车床上让工件旋转、刀具移动，把棒料加工成轴、套等回转体零件。', '["普通车床操作","车工基础","外圆车削","车削加工"]'::jsonb, '["voc-mechanical-three-view","voc-mechanical-tolerance"]'::jsonb, '制图与加工', 'advanced', false, 4),
  ('voc-business-bookkeeping', 'voc-business', 'voc-business-bookkeeping', '借贷记账实务', '以“有借必有贷、借贷必相等”为规则，记录每一笔经济业务的方法。', '["借贷记账","有借必有贷","会计分录编制","复式记账法","会计分录"]'::jsonb, '["voc-business-costing"]'::jsonb, '经营与核算', 'basic', true, 1),
  ('voc-business-marketing-mix', 'voc-business', 'voc-business-marketing-mix', '营销组合策略', '把产品、价格、渠道和促销搭配起来，形成一套完整的市场推广方案。', '["营销组合四要素","4P 营销组合","市场营销组合","营销组合","4P 理论"]'::jsonb, '["voc-business-costing"]'::jsonb, '经营与核算', 'basic', true, 2),
  ('voc-business-complaint', 'voc-business', 'voc-business-complaint', '客户投诉处理', '先安抚情绪、再弄清事实，按流程给出解决方案并跟踪回访，把投诉变信任。', '["客户投诉应对","投诉接待","客诉处理","投诉处理","客户投诉"]'::jsonb, '[]'::jsonb, '', 'basic', false, 3),
  ('voc-business-costing', 'voc-business', 'voc-business-costing', '产品成本核算', '把材料、人工和制造费用归集到产品上，算出每件产品的真实成本。', '["产品成本计算","制造成本归集","单位成本计算","成本核算"]'::jsonb, '["voc-business-bookkeeping","voc-business-marketing-mix"]'::jsonb, '经营与核算', 'advanced', false, 4),
  ('voc-health-vitals', 'voc-health', 'voc-health-vitals', '生命体征测量', '测量体温、脉搏、呼吸和血压，是护理工作中判断身体状况最基本的操作。', '["生命体征","体征测量","体温脉搏血压测量","生命体征监测"]'::jsonb, '["voc-health-cpr","voc-health-fall-prevention"]'::jsonb, '护理与急救', 'basic', true, 1),
  ('voc-health-hand-hygiene', 'voc-health', 'voc-health-hand-hygiene', '七步洗手法', '用流动水和洗手液按七个步骤揉搓，能清除手部大部分微生物，预防交叉感染。', '["手卫生","规范洗手","六步洗手法","洗手七步法"]'::jsonb, '[]'::jsonb, '', 'basic', true, 2),
  ('voc-health-cpr', 'voc-health', 'voc-health-cpr', '心肺复苏操作', '发现有人心跳呼吸骤停时，及时进行胸外按压和人工呼吸，为抢救争取时间。', '["CPR 急救","徒手心肺复苏","胸外按压与人工呼吸","心肺复苏","心肺复苏术"]'::jsonb, '["voc-health-vitals"]'::jsonb, '护理与急救', 'advanced', false, 3),
  ('voc-health-fall-prevention', 'voc-health', 'voc-health-fall-prevention', '老年人防跌倒', '从环境改造、起身习惯和平衡锻炼入手，减少老年人跌倒的风险。', '["老年人跌倒预防","老年防跌倒护理","居家防跌倒","跌倒预防"]'::jsonb, '["voc-health-vitals"]'::jsonb, '护理与急救', 'basic', false, 4),
  ('voc-tourism-check-in', 'voc-tourism', 'voc-tourism-check-in', '前台入住登记', '核对证件、确认预订、收取押金并发放房卡，是酒店前台接待的核心流程。', '["酒店入住登记","前台接待登记","入住办理","前台登记"]'::jsonb, '["voc-tourism-housekeeping"]'::jsonb, '前厅与客房', 'basic', true, 1),
  ('voc-tourism-guiding', 'voc-tourism', 'voc-tourism-guiding', '导游景点讲解', '用清晰有趣的讲解把风景和人文背景讲给游客，让行程更有收获。', '["导游讲解技巧","导游词讲解","景点讲解方法","景点讲解","导游讲解"]'::jsonb, '["voc-tourism-lost-guest"]'::jsonb, '导游带团服务', 'basic', true, 2),
  ('voc-tourism-housekeeping', 'voc-tourism', 'voc-tourism-housekeeping', '客房清洁整理', '按顺序清扫房间、更换布草并补充客用品，让客人住得干净舒适。', '["客房清扫","客房清洁保养","铺床与整理","客房清洁","客房整理"]'::jsonb, '["voc-tourism-check-in"]'::jsonb, '前厅与客房', 'basic', false, 3),
  ('voc-tourism-lost-guest', 'voc-tourism', 'voc-tourism-lost-guest', '游客走失处理', '团队游客走失时，先稳定其余游客并按预案寻找、上报和联系家属。', '["游客走失","走失游客处置","游客走失应急处理","游客走失应急预案"]'::jsonb, '["voc-tourism-guiding"]'::jsonb, '导游带团服务', 'advanced', false, 4);

insert into public.seed_cards (id, title, summary, body, category, level, tags, art, read_minutes, subject_label, seed_cluster_id) values
  ('junior-math-linear-system', '二元一次方程组', '两个一次方程合在一起，通过消元把二元化为一元，就能求出两个未知数。', '含有两个未知数，且每个未知数次数都是一次的方程组，叫二元一次方程组。两个方程要同时成立，解必须同时满足它们。比如两种笔记本共买五本、共花三十六元，就能设两个未知数来列式。

解法的关键是消元：先去掉一个未知数，把它变成会解的一元一次方程。代入消元法从一个方程里用含一个未知数的式子表示另一个，再代入另一个方程；加减消元法把两式相加或相减，消去系数相同或相反的未知数。

求出解后要代回原方程组检验，并留意是否符合实际，比如本数不能是小数。消元思想还会用在三元一次方程组里，复杂问题可以逐次化简。', 'math', 'basic', '["方程组","消元","代入消元","加减消元"]'::jsonb, 'balance', 1, '数学', 'junior-math'),
  ('junior-math-inverse-proportion', '反比例函数', '两个变量的乘积不变，一个变大另一个就变小，这样的关系就是反比例函数。', '两个变量的乘积保持不变，一个量增大时另一个反而减小，这样的关系叫反比例函数，可写成 y=k/x，k 是不为零的常数。比如路程一定时，走得越快，用时越少。

反比例函数的图象是两支曲线，叫双曲线。k 大于零时，两支分别在第一、三象限，每一支上 y 随 x 增大而减小；k 小于零时，两支在第二、四象限，每一支上 y 随 x 增大而增大。曲线无限接近坐标轴，却不相交。

生活里常见反比例关系：长方形面积一定时，长和宽成反比例；工作总量一定时，人数越多，人均负担越少。注意只有同一象限内才能比较增减，不能把两支连起来看。', 'math', 'basic', '["反比例函数","双曲线","函数图象","增减性"]'::jsonb, 'growth', 1, '数学', 'junior-math'),
  ('junior-math-congruent-triangles', '全等三角形', '能够完全重合的两个三角形叫全等三角形，对应边、对应角分别相等。', '能够完全重合的两个三角形叫作全等三角形，它们的对应边相等，对应角相等。重合时互相重合的顶点、边和角，分别叫对应顶点、对应边和对应角。书写全等时，对应顶点要写在对应位置。

判定全等常用的方法有边边边、边角边、角边角和角角边；直角三角形还可以用斜边和一条直角边对应相等来判定。要注意，两边及其中一边的对角相等，并不能保证两个三角形全等。

证明时先指明在哪两个三角形中，再按顺序列出条件、写明依据，得出全等，最后由全等推出对应边或对应角相等。画图标出已知条件有助于找齐条件，必要时可添辅助线构造全等三角形。', 'math', 'advanced', '["全等三角形","几何证明","对应边","辅助线"]'::jsonb, 'triangle', 2, '数学', 'junior-math'),
  ('math-pythagorean', '勾股定理', '直角三角形两条直角边的平方和，恰好等于斜边的平方。', '在一个直角三角形里，两条直角边的平方和，正好等于斜边的平方，写成式子就是 a² + b² = c²，其中 c 是直角所对的斜边。例如两条直角边分别是 3 和 4，斜边就是 5。

这条定理古已有之。中国古代把较短的直角边叫“勾”，较长的叫“股”，斜边叫“弦”，《周髀算经》里记载了“勾三股四弦五”。人们也常用拼图或面积关系来证明它。

使用时要注意，它只适用于直角三角形，斜边一定对着直角。反过来，如果三角形三边满足 a² + b² = c²，它一定是直角三角形，这个逆定理常用来判断墙角是否成直角。', 'math', 'basic', '["勾股定理","直角三角形","面积证明"]'::jsonb, 'triangle', 1, '数学', 'junior-math'),
  ('junior-physics-density', '密度与物质鉴别', '单位体积某种物质的质量叫密度，它是鉴别物质、解释沉浮的重要依据。', '单位体积某种物质的质量叫作这种物质的密度。水的密度约为一千千克每立方米，即每立方厘米一克；铁的密度比水大，所以铁块放进水里会下沉。密度是物质的一种特性，同种物质状态不变时，密度通常不随质量和体积而改变。

测固体密度，一般先用天平测质量，再用量筒和排水法测体积，用质量除以体积。注意单位换算：一克每立方厘米等于一千千克每立方米。物体吸水或形状不规则时，方法要相应调整。

密度可用于初步鉴别物质，但同种物质的密度会随温度、状态略有变化，测得结果只能作为依据之一。冰浮在水面、热气球升空，都与密度差异有关。', 'physics', 'basic', '["密度","物质鉴别","排水法","质量与体积"]'::jsonb, 'water', 1, '物理', 'junior-physics'),
  ('junior-physics-sound', '声音的产生与传播', '物体振动发出声音，声音要靠介质以波的形式传播，真空里传不出去。', '声音是由物体振动产生的。用手按住正在发声的音叉，声音就会停止；人说话靠声带振动，敲鼓靠鼓面振动。振动停止，发声也停止，但之前发出的声音还会继续传播一段时间。

声音的传播需要介质，固体、液体和气体都能传声。声音在介质中以波的形式传播，介质中的质点只是来回振动，并不随声波一起迁移。真空不能传声，宇航员在太空中必须借助电子设备通话。

声音在固体中通常比在空气中传播得快，常温下在空气中每秒约三百四十米。声音遇到障碍物会反射形成回声，原声与回声相隔足够久才能分辨。音调由频率决定，响度与振幅有关。', 'physics', 'basic', '["声波","振动","介质","回声"]'::jsonb, 'wave', 1, '物理', 'junior-physics'),
  ('junior-physics-series-parallel-circuits', '串联与并联电路', '串联电路只有一条电流路径，并联电路有多条，两种连接方式各有特点。', '把用电器逐个顺次连接，电流只有一条路径，叫串联；把用电器并列接在两点之间，电流有多条路径，叫并联。家庭电路中的电灯、插座大多是并联的，这样各用电器能独立工作。

串联电路中各处电流相等，总电压等于各部分电压之和；一处断路，整个电路就断开。并联电路各支路电压相等，干路电流等于各支路电流之和；一条支路断开，其他支路仍能工作。

连接电路时开关要断开，滑动变阻器调到阻值最大处；电流表串联、电压表并联，并选合适量程。串联可分压，并联可分流，这些特点常用来判断电路故障和设计电路。', 'physics', 'advanced', '["串联","并联","电流路径","电路连接"]'::jsonb, 'force', 2, '物理', 'junior-physics'),
  ('physics-newton-first', '牛顿第一定律', '物体所受合力为零时，会保持静止或匀速直线运动。', '牛顿第一定律说：如果物体受到的合力为零，它就会保持静止，或者以恒定速度沿直线运动。物体不需要力来“维持”运动，力改变的是运动状态。这种保持原有运动状态的性质叫惯性，质量越大，惯性越大。

日常生活中，摩擦力和空气阻力常常让我们以为“不推就会停”。其实停下来的原因正是这些阻力。公交车刹车时，乘客的身体仍想按原来的速度前进，于是向前倾；安全带正是用来约束这种惯性运动的。

要注意，定律说的是合力为零，而不是完全不受力。物体匀速运动时可能受到多个力，只是相互抵消。牛顿第一定律也定义了惯性参考系，是经典力学的起点。', 'physics', 'basic', '["牛顿第一定律","惯性","合力","参考系"]'::jsonb, 'force', 1, '物理', 'junior-physics'),
  ('physics-energy-conservation', '能量守恒', '能量不会凭空产生或消失，只会在不同形式之间转化。', '能量守恒定律说：孤立系统的能量总量保持不变。能量不会凭空产生或消失，只会从一种形式转化成另一种形式，或者从一个物体转移到另一个物体。势能、动能和化学能都是它的不同形式。

生活中的“耗能”其实不是能量消失。电灯把电能变成光和热，汽车把燃料的化学能变成运动、热量和声音，最终很多能量以低温热能散到环境里。能量还在，却变得更难利用，所以我们觉得它被“用掉”了。

爱因斯坦的质能关系式 E=mc² 说明，质量和能量是等价的，核反应中微小的质量变化会释放出巨大能量。现实中的能量转化总有损耗，工程师关心的是效率和能量的品质。', 'physics', 'basic', '["能量守恒","能量转化","质能等价","效率"]'::jsonb, 'force', 1, '物理', 'junior-physics'),
  ('junior-biology-cell-structure', '细胞的基本结构', '细胞是生物体的基本单位，细胞膜、细胞质和细胞核分工合作，完成生命活动。', '细胞是生物体结构和功能的基本单位。动植物细胞大多有细胞膜、细胞质和细胞核：细胞膜把细胞与外界分开并控制物质进出；细胞质中分布着多种结构，许多生命活动在这里进行；细胞核内有遗传物质。

植物细胞与动物细胞不完全相同。植物细胞通常有细胞壁、液泡和叶绿体，细胞壁起支持和保护作用；动物细胞没有这些结构，形态也更多样。但并非所有植物细胞都含叶绿体，根部细胞通常就没有。

细胞各部分分工合作，细胞膜具有选择透过性，让有用物质进入、废物排出；细胞核中的遗传信息指导生命活动。除病毒外，生物体都由细胞构成。', 'biology', 'basic', '["细胞膜","细胞核","细胞器","动植物细胞"]'::jsonb, 'cell', 1, '生物', 'junior-biology'),
  ('junior-biology-blood-circulation', '血液循环', '心脏推动血液在血管里循环流动，把氧气和养料送到全身，并带走废物。', '血液在心脏和血管组成的管道系统中循环流动，叫血液循环。心脏主要由心肌构成，像泵一样收缩和舒张，推动血液流动。血管分为动脉、静脉和毛细血管，毛细血管壁很薄，适合物质交换。

血液循环分为体循环和肺循环。体循环中，血液从左心室出发，经主动脉流到全身各处，把氧气和养料送给细胞，再经上下腔静脉流回右心房；肺循环中，血液从右心室经肺动脉到肺部，排出二氧化碳、获得氧气，再流回左心房。

血液中红细胞含血红蛋白，负责运输氧气；白细胞参与防御，血小板与凝血有关。适量运动、均衡饮食和不吸烟，有助于心血管健康。', 'biology', 'basic', '["体循环","肺循环","心脏","血红蛋白"]'::jsonb, 'cell', 1, '生物', 'junior-biology'),
  ('junior-biology-heredity-dominance', '基因的显性与隐性', '同一性状常由一对基因控制，显性与隐性基因的搭配影响表现出来的性状。', '基因是含遗传信息的片段，体细胞中成对存在。控制同一性状的一对基因有显性和隐性之分，显性基因用大写字母表示，隐性基因用小写字母表示；显性基因存在时，隐性基因的作用往往表现不出来。

以豌豆高茎和矮茎为例，高茎为显性，矮茎为隐性。纯种高茎与矮茎杂交，后代表现为高茎；这些高茎再自交，后代会出现矮茎，比例约为三比一。可见矮茎性状并未消失，只是被显性基因掩盖了。

人的单眼皮和双眼皮、卷舌与不卷舌等性状也受基因控制。近亲之间携带相同隐性致病基因的机会较大，所以法律禁止近亲结婚，这有科学依据。', 'biology', 'advanced', '["显性基因","隐性基因","孟德尔","性状遗传"]'::jsonb, 'dna', 2, '生物', 'junior-biology'),
  ('biology-photosynthesis', '光合作用', '植物利用光能，把二氧化碳和水合成有机物并放出氧气。', '光合作用是绿色植物、藻类和某些细菌利用光能，把二氧化碳和水转变成有机物并释放氧气的过程。它把光能储存为化学能，也为几乎所有生态系统提供食物和氧气。

光合作用主要发生在叶绿体中，分两大步骤。光反应需要光，在类囊体膜上进行，把水分解并释放氧气；随后的阶段不需要光，在叶绿体基质中利用前一步产生的能量，把二氧化碳固定成糖。植物呈绿色，是因为叶绿素吸收红光和蓝紫光较多，反射绿光。

释放的氧气来自水而不是二氧化碳，这已由同位素示踪实验证实。植物自身也在不停进行细胞呼吸，白天光合作用通常强于呼吸作用，表现为净释放氧气。', 'biology', 'basic', '["光合作用","叶绿体","光反应","氧气来源"]'::jsonb, 'leaf', 1, '生物', 'junior-biology'),
  ('biology-cellular-respiration', '细胞呼吸', '细胞把有机物氧化分解，释放能量并制造通用的能量货币。', '细胞呼吸是细胞分解有机物，释放能量并储存在 ATP 中的过程。以葡萄糖为例，有氧时它最终被氧化成二氧化碳和水。它和燃烧很像，但细胞把能量分步释放，一部分存进 ATP，一部分变成热量。

有氧呼吸主要在线粒体进行：葡萄糖先在细胞质中分解成丙酮酸，这一步叫糖酵解；产物进入线粒体后被彻底氧化，电子最终交给氧气生成水。氧气是电子传递链的最终受体，缺氧时链就停。

缺氧或剧烈运动时，细胞能无氧呼吸，动物细胞产生乳酸，酵母菌产生酒精和二氧化碳，产能效率远低于有氧呼吸。日常说的“呼吸”指肺部气体交换，细胞呼吸却发生在每个活细胞。', 'biology', 'basic', '["细胞呼吸","线粒体","糖酵解","无氧呼吸"]'::jsonb, 'cell', 1, '生物', 'junior-biology'),
  ('junior-chemistry-physical-chemical-change', '物理变化与化学变化', '没有生成新物质的变化叫物理变化，生成了新物质的变化叫化学变化。', '物质发生变化时，如果没有生成新物质，就是物理变化，例如冰融化成水、酒精挥发。如果有新物质生成，就是化学变化，也叫化学反应，例如木柴燃烧、铁生锈。判断依据是有没有新物质生成，而不是看是否发光、发热。

化学变化常伴随发光、放热、变色、放出气体或生成沉淀，但只能作辅助判断。电灯通电发光放热，却没有生成新物质，属于物理变化；蜡烛燃烧时既有熔化，又有新物质生成，主要属于化学变化。

两种变化常同时发生。化学变化中一定伴随物理变化，如蜡烛燃烧时蜡先熔化；物理变化中却不一定有化学变化。分清它们，是学习化学的起点。', 'chemistry', 'basic', '["物理变化","化学变化","新物质","实验现象"]'::jsonb, 'flask', 1, '化学', 'junior-chemistry'),
  ('junior-chemistry-solution', '溶解与溶液', '一种物质分散到另一种物质里形成均一、稳定的混合物，这就是溶液。', '一种或几种物质分散到另一种物质里，形成均一、稳定的混合物，叫作溶液。被溶解的物质叫溶质，能溶解其他物质的物质叫溶剂。水是最常用的溶剂，碘能溶于酒精，却几乎不溶于水。

在一定温度和溶剂量下，固体溶质的溶解量有限；达到限度后不能再溶解的溶液叫饱和溶液。饱和溶液与不饱和溶液在一定条件下可相互转化，升温、加水通常能让饱和溶液变成不饱和溶液。

溶液在生活中很常见：食盐水、糖水、生理盐水都是溶液。溶液均一、稳定，只要外界条件不变，溶质不会自行沉降。洗洁精去油污则利用乳化作用，把油分散成小液滴，并不形成真正的溶液。', 'chemistry', 'basic', '["溶液","溶质与溶剂","饱和溶液","乳化"]'::jsonb, 'water', 1, '化学', 'junior-chemistry'),
  ('junior-chemistry-conservation-of-mass', '质量守恒定律', '参加化学反应的各物质质量总和，等于反应后生成的各物质质量总和。', '参加化学反应的各物质的质量总和，等于反应后生成的各物质的质量总和，这就是质量守恒定律。它的微观解释是：化学反应前后，原子的种类、数目和质量都没有改变，只是原子重新组合成了新的分子。

验证质量守恒定律时，有气体参加或生成的反应要在密闭装置中进行。白磷在密闭容器中燃烧，冷却后称量，总质量不变；若容器敞开，生成的白烟逸出，称得的质量会变小，这并不违反定律。

质量守恒定律是书写化学方程式和进行相关计算的基础。由它可知，化学反应中元素种类不变、原子种类不变；依据反应物和生成物的质量关系，可以求出未知物质的质量。', 'chemistry', 'advanced', '["质量守恒","原子","化学方程式","密闭装置"]'::jsonb, 'balance', 2, '化学', 'junior-chemistry'),
  ('chemistry-atomic-structure', '原子结构', '原子由原子核和核外电子组成，元素的区别在于质子数。', '原子是化学变化中不再分割的基本单位。中心是很小的原子核，由带正电的质子和不带电的中子组成；核外是带负电的电子。原子核占的空间极小，却集中了原子绝大部分的质量。

决定元素种类的是质子数。质子数相同、中子数不同的原子互为同位素，例如氢的氕、氘、氚，中子数依次为零、一、二，化学性质相近，质量却不同。中性原子里电子数等于质子数；失去或得到电子后，原子就变成离子。

电子并不像行星那样沿固定轨道绕核运行，而是在核周围形成按能级排布的电子云。最外层电子的数量对化学性质影响最大，这也解释了为什么同一族元素往往性质相似。', 'chemistry', 'basic', '["原子结构","质子","同位素","电子云"]'::jsonb, 'atom', 1, '化学', 'junior-chemistry'),
  ('chemistry-acid-base', '酸碱中和', '酸和碱相遇生成盐和水，本质是氢离子与氢氧根离子结合。', '酸和碱是两类性质相对的物质。酸能给出氢离子，碱能结合氢离子。酸溶液里氢离子浓度较高，能使紫色石蕊变红；碱溶液里氢氧根离子浓度较高，能使石蕊变蓝。酸碱绝不能品尝或接触皮肤。

中和反应中，氢离子与氢氧根离子结合成水，其余离子组成盐。像盐酸和氢氧化钠反应，生成氯化钠和水。恰好完全反应时溶液不一定呈中性；常温下 pH 等于七才表示中性。

胃酸过多时，会用含氢氧化铝或碳酸氢钠的胃药，小苏打也能中和面团发酵产生的酸。酸碱强弱看电离程度，浓稀则指浓度，两者不同。强酸强碱腐蚀性强，溅到皮肤或眼睛应立即用大量清水冲洗并就医。', 'chemistry', 'basic', '["酸碱中和","氢离子","指示剂","胃酸"]'::jsonb, 'flask', 1, '化学', 'junior-chemistry'),
  ('junior-earth-day-night-time-zones', '昼夜交替与时区', '地球自西向东自转带来昼夜交替；不同经度时刻不同，于是划分了时区。', '地球是不透明的球体，太阳只能照亮它的一半，所以地球上总有地方是白天，有地方是黑夜。地球不停自西向东自转，昼夜就不断交替，一天大约二十四小时就是自转一周所用的时间。

由于地球自西向东转，东边的地点比西边先看到日出，时刻也更早。为统一时间，全球按经度划分为二十四个时区，相邻时区相差一小时。我国统一使用北京时间，即东八区的区时；新疆等地实际日出较晚。

越过国际日界线时，日期要相应加减一天。计算时区时，先分清东时区还是西时区，再确定加减。昼夜交替使地表温度不至于过高或过低，也给生物带来昼夜节律。', 'earth', 'basic', '["地球自转","昼夜交替","时区","日界线"]'::jsonb, 'earth', 1, '天文与地球', 'junior-earth'),
  ('junior-earth-weather-climate', '天气与气候', '天气是短时间的大气状况，气候是多年平均；预报依据观测和数值计算作出。', '天气指某地短时间内的大气状况，如晴、雨、气温和风力，随时可能变化；气候指某地多年的天气平均状况，比较稳定，常用气温和降水描述。说「今天很热」是天气，「这里夏季炎热多雨」是气候。

天气预报依靠气象观测、卫星云图和数值计算作出。观测站、探空气球和卫星收集温度、气压、湿度、风向等数据，再结合天气系统移动推断未来变化。预报越往后越不确定，强对流天气要及时关注最新预警。

冷暖锋和气旋、反气旋是常见天气系统：冷锋过境常带来降温、大风和降水，暖锋多带来连续性降水，气旋中心气流上升常成云致雨。看懂天气图有助于理解预报。', 'earth', 'basic', '["天气","气候","天气预报","锋面"]'::jsonb, 'water', 1, '天文与地球', 'junior-earth'),
  ('junior-earth-solar-system', '太阳系与八大行星', '太阳是太阳系的中心天体，八大行星沿轨道绕它运行，地球只是其中一颗。', '太阳系由太阳、八大行星、矮行星、卫星、小行星和彗星等组成，太阳占据其中绝大部分质量。八大行星离太阳由近到远依次是水星、金星、地球、火星、木星、土星、天王星和海王星，都沿近似椭圆的轨道绕太阳公转。

行星可分为两类：水星、金星、地球、火星靠近太阳，主要由岩石构成，体积较小；木星、土星、天王星、海王星体积巨大，主要由气体和冰物质构成。火星和木星之间还有小行星带。

太阳系尺度巨大，光从太阳到地球约需八分钟，到海王星要几个小时。彗星由冰和尘埃组成，靠近太阳时会形成彗尾。认识太阳系，能看清地球在宇宙中的位置。', 'earth', 'advanced', '["太阳系","八大行星","类地行星","公转"]'::jsonb, 'moon', 2, '天文与地球', 'junior-earth'),
  ('earth-moon-phases', '月相', '月亮本身不发光，月相变化源于我们观看受光半球的角度不同。', '月亮本身不发光，月光是它反射的太阳光。任何时候，太阳只能照亮月球面向它的一半。随着月球绕地球公转，日、地、月三者的相对位置不断改变，我们看到的被照亮部分随之变化，这就是月相。

月相循环大致经历新月、蛾眉月、上弦月、凸月、满月、下弦月和残月，再回到新月，一个周期约 29.5 天。新月时月亮位于太阳和地球之间，亮面背对我们，几乎看不见；满月时地球在太阳和月亮之间，我们几乎看到整个亮面。月相不是地球影子遮挡造成的，那是月食。

月亮每天大约比前一天晚升起五十分钟。月球自转与公转周期相同，因此始终以同一面朝着地球。', 'earth', 'basic', '["月相","朔望月","地月关系","潮汐锁定"]'::jsonb, 'moon', 1, '天文与地球', 'junior-earth'),
  ('earth-seasons', '四季成因', '四季更替主要因为地轴倾斜，使阳光直射点南北移动。', '四季更替的主因不是地球离太阳远近，而是地轴倾斜。地轴相对公转轨道面的垂线倾斜约 23.5 度，倾斜方向在公转中基本不变。北半球朝向太阳时，阳光更直射、白昼更长，接收热量更多；南半球则是冬季。

地球一月初过近日点，七月初过远日点，恰与北半球冬夏相反，说明距离不是主因。阳光更直射时，同样一束光摊开面积更小，地面得到更多能量；白昼更长，加热时间也更长。两者叠加，造成季节差异。

春分秋分时太阳直射赤道，全球昼夜大致等长。南北半球季节总是相反；赤道附近全年阳光变化小，季节差异不明显，高纬度冬季白昼很短，季节反差更大。', 'earth', 'basic', '["四季","地轴倾角","直射点","昼夜长短"]'::jsonb, 'earth', 1, '天文与地球', 'junior-earth'),
  ('earth-water-cycle', '水循环', '水在海洋、大气和陆地之间循环，太阳能和重力驱动着它。', '水循环是水在地球各圈层之间迁移转化的过程。太阳照射使海洋、湖泊和土壤中的水蒸发，植物也通过蒸腾把水汽送入大气。水汽上升冷却凝结成云，云滴增大到空气托不住时，就以雨、雪降落。落到陆地的水，一部分渗入地下，一部分汇成河流，最终流回海洋。

驱动循环的能量来自太阳，重力让降水和径流回到低处。它把热量从低纬度带向高纬度，也把水从海洋输送到陆地，是淡水资源更新的基础。

水循环各环节都可能受人类活动影响：硬化地面会减少下渗、增加径流，砍伐森林影响蒸腾，污染则会降低可用水量。淡水更新速度和分布有限，节约用水和保护水源始终重要。', 'earth', 'basic', '["水循环","蒸发","降水","径流"]'::jsonb, 'water', 1, '天文与地球', 'junior-earth'),
  ('earth-plate-tectonics', '板块运动', '岩石圈分为若干板块，它们的相对运动塑造了地震、山脉和大陆。', '地球最外层的岩石圈分成许多板块，漂浮在较软的地幔之上，随地幔对流和自身重力缓慢移动，每年只移动几厘米。大陆漂移的想法由魏格纳在二十世纪初提出，后来海底扩张和古地磁证据支持了板块构造学说。

板块边界是地质活动最活跃的地方。板块相互分离时形成大洋中脊和裂谷；碰撞时，密度大的大洋板块俯冲到另一板块之下，形成海沟和火山弧，大陆板块相撞则隆起成高大山脉，喜马拉雅山就是这样形成的；板块错动滑过时易发生地震。

板块运动还解释了大西洋在变宽、红海正孕育新的大洋。它的能量来自地球内部，与太阳辐射关系不大，和气候系统是两套驱动。', 'earth', 'basic', '["板块构造","地幔对流","俯冲带","地震带"]'::jsonb, 'earth', 1, '天文与地球', 'junior-earth'),
  ('junior-economics-budget', '收支与预算', '把收入和支出摊开来安排就是预算，它帮我们把有限的钱花在更需要的地方。', '预算就是提前安排收入怎么花。拿到零花钱或压岁钱，可以先列出这段时间的收入，再写下必须支出的项目，比如文具、交通，剩下的再考虑娱乐、礼物和储蓄。收入与支出相抵，差额就是结余或超支。

做预算时，可以按「需要、想要、储蓄」三类分配：先保证学习和生活必需，再留出一部分应对意外，最后安排娱乐消费。记账是预算的好帮手，把每天的花销记下来，月底对照，就能发现钱都去了哪里。

预算不是限制消费，而是让钱花得更有计划。遇到想买的大件，可以先攒钱，比较价格和实际需求，再决定是否购买；预算也要留有余地，临时超支要及时调整。', 'economics', 'basic', '["预算","记账","收支平衡","储蓄"]'::jsonb, 'balance', 1, '经济与决策', 'junior-economics'),
  ('junior-economics-advertising', '广告与消费决策', '广告用画面、口号和明星增强劝说力，买东西前要想清楚自己是否真的需要。', '广告是商家传递商品信息、影响购买意愿的手段。它常借助明亮画面、响亮口号、专家或明星的推荐，让人对商品产生好感。广告更愿意强调优点，对缺点往往一笔带过，所以它只是信息之一。

面对广告，可以先分清自己在买什么：是商品本身，还是广告带来的身份感、从众感和限时优惠的紧迫感。看到「限时抢购」「全网最低」时，先冷静几小时，比一比不同店家的价格和评价，想想自己是否真的需要。

正规广告也要遵守法律，不能随意夸大效果。学会看配料表、参数和真实用户评价，比只看宣传语更可靠。把广告当作信息来源之一而非唯一依据，才能做出理性选择。', 'economics', 'basic', '["广告","消费决策","理性消费","信息甄别"]'::jsonb, 'supply', 1, '经济与决策', 'junior-economics'),
  ('junior-economics-risk-insurance', '风险与保险', '生活中有意外和损失的可能，保险把风险分摊给许多人，帮个人渡过难关。', '风险是损失发生的可能性。骑车可能摔倒、家里可能失火、生病需要住院，这些事不一定发生，但一旦发生，往往要花不少钱。保险就是把许多人的小额保费汇集起来，用来补偿少数人遭遇的大额损失。

保险的基本思路是风险分担：投保人缴纳保费，保险公司用这笔钱补偿出险的人。保险合同会写明保什么、不保什么、赔多少。买保险前要看清保障范围、免责条款和等待期，不能只看价格或宣传。

保险不能消灭风险，只能减轻损失。我们更应做好预防，比如戴头盔、注意用火用电、坚持锻炼；也可以留一笔应急储蓄。保险、储蓄和预防配合起来，才是完整的风险管理。', 'economics', 'advanced', '["风险","保险","保费","风险分担"]'::jsonb, 'probability', 2, '经济与决策', 'junior-economics'),
  ('junior-learning-sleep-memory', '睡眠与记忆', '睡眠不是浪费时间，它帮助大脑整理和巩固白天学到的内容，也恢复注意力。', '人一生中有相当多的时间在睡觉。睡眠时大脑并没有完全休息，而是在整理白天获得的信息：一些重要的内容被反复加工，逐渐变成更稳定的长期记忆。这就是为什么睡一觉之后，刚学的东西可能记得更牢。

睡眠还帮助恢复注意力和反应速度。睡眠不足时，人容易走神、记不住、情绪烦躁，学习效率下降。初中生通常需要八到十小时睡眠；长期熬夜后再靠周末补觉，效果有限，生物钟会被打乱。

想睡得好，可以固定作息，睡前少看手机，白天适当运动。把背诵和练习放在睡前一段时间，第二天再主动回忆一次，也符合记忆巩固的规律。把睡眠当作学习的一部分，而不是对手。', 'learning', 'basic', '["睡眠","记忆巩固","作息","注意力"]'::jsonb, 'memory', 1, '学习与心理', 'junior-learning'),
  ('junior-learning-growth-mindset', '成长型思维', '相信能力能通过练习和策略提升，遇挫更愿意找方法坚持，这就是成长型思维。', '成长型思维指相信能力可以通过努力、练习和好方法不断提高；与之相对的是固定型思维，认为聪明与否天生注定。考砸时，成长型思维的人会想「哪里没弄懂」，而不是给自己贴上「我学不好」的标签。

这种想法会影响行动。相信能力能变的人，更愿意选有挑战的任务，遇到困难坚持得更久，也更容易把批评当作反馈。认为能力有限的人，可能因怕失败而回避挑战，错失练习机会。

不过，光喊「努力就行」并不够。无效的重复刷题和空泛表扬未必带来进步，真正起作用的是有目标的练习、及时反馈和好方法。也要看到每个人起点不同，不把一时结果简单归因于意志。', 'learning', 'basic', '["成长型思维","固定型思维","反馈","努力"]'::jsonb, 'growth', 1, '学习与心理', 'junior-learning'),
  ('junior-learning-metacognition', '元认知与自我检查', '元认知是对自己思考的觉察与调控，会计划、监控和反思，学习才更有方向。', '元认知可以简单理解为「对思考的思考」：知道自己懂没懂、用的是哪种方法、卡在哪里。它包括计划、监控和调节：做题前想清楚目标和步骤，做题时留意是否偏题，做完后检查答案并总结方法。

许多同学上课听懂了，就以为掌握了，其实只是熟悉。元认知能力强的人会主动自测：合上书，用自己的话复述概念，重做错题，或者讲给同学听。讲不清楚的地方，就是要补的地方。

培养元认知可以从几个小习惯开始：睡前回想今天学了什么；每周整理错题，标明错误原因；考试后分析时间分配和审题失误。反思不是自责，而是根据证据调整下一步的做法。', 'learning', 'advanced', '["元认知","自我监控","错题反思","学习计划"]'::jsonb, 'focus', 2, '学习与心理', 'junior-learning'),
  ('junior-tech-internet-ip', '互联网与IP地址', '互联网连接全球网络，数据被切成数据包，靠IP地址和路由器找到目的地。', '互联网把世界各地的计算机网络连接在一起。我们发送一条消息或打开一张图片时，数据会被切成一个个小数据包，每个包上都写有发送方和接收方的地址，然后沿不同路径在网络中传输，到达后再按序拼合。

这里的地址就是IP地址，标识设备在网络中的位置；容易记的域名则通过DNS解析成IP地址，好比用通讯录查电话号码。数据包经许多路由器转发，每个路由器根据地址选择下一段路。

数据被分成小包并可以走不同路线，所以互联网的某段线路出故障时，数据往往还能绕道送达。但网络并不绝对安全，不随意点陌生链接、保护个人账号，是用网的基本常识。', 'tech', 'basic', '["IP地址","数据包","DNS","路由器"]'::jsonb, 'binary', 1, '计算机与逻辑', 'junior-tech'),
  ('junior-tech-variable-assignment', '变量与赋值', '变量是存放数据的命名容器，赋值把右边的值存进去；程序由此一步步处理数据。', '在程序里，变量是存放数据、可以命名的容器，比如用 score 记录游戏得分。赋值语句把等号右边算出的值存进左边的变量，例如 score = 0 表示把零存给 score。等号在这里表示「存入」，不是数学上的「相等」。

变量里的值可以在运行中改变。先写 x = 5，再写 x = x + 3，第二句会先算出右边的八，再存回 x，所以 x 变成八。变量还能存文字、真假值等不同类型的数据。

给变量起名要清楚表达用途；使用前最好先赋值，否则可能取出空值而出错。理解「取出—计算—存回」的顺序，是读懂和编写程序的基础。', 'tech', 'basic', '["变量","赋值","程序","数据类型"]'::jsonb, 'logic', 1, '计算机与逻辑', 'junior-tech'),
  ('junior-tech-password-security', '密码与信息安全', '密码是账号的第一道防线，加密让信息被截获后也难以读懂；安全习惯同样重要。', '密码是账号的第一道防线。设置密码时，应使用足够长、混合大小写字母、数字和符号的组合，不要用生日、姓名拼音或「123456」等容易猜到的内容。不同网站最好用不同密码，避免一处泄露、处处被盗。

网站通常不保存明文密码，而是保存难以反推的结果；传输时常用加密，让信息被截获后也难以读懂。加密和解密需要密钥。地址栏的小锁表示连接已加密，但不代表网站一定可信。

还要警惕钓鱼网站和诈骗短信：它们伪装成银行、快递或熟人，诱骗你输入密码或验证码。验证码相当于第二把钥匙，绝不能告诉别人；发现账号异常，要及时改密码并联系平台。', 'tech', 'advanced', '["密码","加密","钓鱼网站","账号安全"]'::jsonb, 'binary', 2, '计算机与逻辑', 'junior-tech'),
  ('senior-math-trig-periodic', '三角函数的周期', '正弦、余弦函数随角度增大重复取值，周期刻画这种规律，也决定了图象的形状。', '把角看作可以转动的量，正弦和余弦值会按固定节奏重复出现。比如 30° 与 390° 相差 360°，两者的正弦值相同。这种每隔固定角度就重复一次的性质叫作周期性，重复一次所需的最小正角叫最小正周期。

正弦、余弦函数的最小正周期都是 2π；对形如 y = sin(ωx + φ) 的函数，周期是 2π 除以 ω 的绝对值，与振幅和初相无关。图象上表现为每隔一个周期就完整重现一次，所以研究一个周期内的性质就够用了。

周期性与奇偶性、单调性配合，能解释交流电、潮汐和声音振动等现象。判断周期时先看清自变量用角度还是弧度，避免把 360° 和 2π 混用。', 'math', 'basic', '["三角函数","周期性","图象与性质"]'::jsonb, 'wave', 1, '数学', 'senior-math'),
  ('senior-math-vector-decomposition', '平面向量的分解', '选定两个不共线的向量作基底，平面内任一向量都能唯一表示为它们的线性组合。', '平面内取两个不共线的向量 e₁、e₂，任意向量 a 都可写成 a = x e₁ + y e₂，系数 x、y 唯一。这就是平面向量基本定理，e₁、e₂ 叫作基底。分解的关键，是把斜着的向量换成两个方向的分量。

最常用的是正交分解：取互相垂直的单位向量 i、j，把向量写成 (x, y)。长度可用勾股定理计算，加减法变成坐标相加减，数量积等于坐标乘积之和。力沿斜面和垂直斜面分解，可分别处理运动与压力。

向量把几何关系代数化。证明三点共线、求两直线夹角、判断垂直，都可通过坐标运算完成。注意基底必须不共线，零向量不能单独充当基底。', 'math', 'basic', '["平面向量","正交分解","基向量"]'::jsonb, 'triangle', 1, '数学', 'senior-math'),
  ('senior-math-derivative-rate', '导数与瞬时变化率', '导数刻画函数在某一点的瞬时变化率，也是切线的斜率，可用来判断增减快慢。', '平均速度描述一段时间的整体快慢。时间间隔越来越小，平均速度趋近一个确定值，这就是瞬时速度。类似地，函数值改变量与自变量改变量之比是平均变化率，当改变量趋于零时，它的极限就是该点的导数。

几何上，两点无限接近时割线斜率趋于切线斜率，所以导数等于该点切线的斜率。对 y = x²，在 x = 1 处取很小增量，算出导数为 2；一般地，x 的 n 次方的导数是 n 乘 x 的 n 减一次方。

导数大于零说明函数在该点附近上升，小于零说明下降，绝对值反映变化快慢。它可求切线、求极值，也描述速度、电流和人口增长。注意趋近不等于到达，导数是极限意义下的结果。', 'math', 'advanced', '["导数","瞬时变化率","切线","极限思想"]'::jsonb, 'growth', 2, '数学', 'senior-math'),
  ('math-law-of-large-numbers', '大数定律', '试验次数越多，事件发生的频率就越接近它的理论概率。', '抛一枚均匀硬币，正面朝上的概率是二分之一。只抛几次，结果可能一边倒；抛得足够多，正面出现的频率会稳定在二分之一附近。这种“次数越多，频率越接近概率”的规律，就是大数定律。

严格地说，大数定律描述的是样本平均值随样本量增大而趋近总体期望值。它要求每次试验相互独立、分布相同，且期望值存在。它不是“抛了十次反面，接下来就该轮到正面”。硬币没有记忆，这就是赌徒谬误。

大数定律也解释了为什么调查要讲样本量。样本太小时，偶然波动很容易被当成规律，有人称之为“小数定律”陷阱。看到小样本的惊人结论时，先问一句：样本够大吗？', 'math', 'advanced', '["大数定律","概率","样本量","赌徒谬误"]'::jsonb, 'probability', 2, '数学', 'senior-math'),
  ('senior-physics-newton-second', '牛顿第二定律', '物体加速度的大小与合外力成正比、与质量成反比，方向与合外力相同。', '物体受合外力时，运动状态会改变。牛顿第二定律指出：加速度与合外力成正比，与质量成反比，方向与合外力相同，记作 F = ma。式中的 F 是合力，不是某个分力。

同样大小的力，作用在质量更大的物体上，加速度更小，说明质量是惯性的量度。用同样大小的力推空车和满载车，空车启动更快。已知受力和质量可预测运动，知道质量和加速度也能求合力。

应用时先选研究对象，画受力图，把力沿运动方向和垂直方向分解。质量用千克、加速度用米每二次方秒时，力的单位是牛顿。力与加速度瞬时对应，合力一变，加速度立即改变。', 'physics', 'basic', '["牛顿第二定律","加速度","合外力","质量"]'::jsonb, 'force', 1, '物理', 'senior-physics'),
  ('senior-physics-electric-field-potential', '电场与电势', '电荷周围存在电场；电场力做功与路径无关，可用电势描述电场的能量性质。', '电荷周围的空间存在电场，放入其中的电荷会受到电场力。用电场力与电荷量之比定义电场强度，它描述电场的力的性质。用电场线可以形象表示场强的方向和大致强弱，线越密处场强越大。

电场力做功只与起点、终点位置有关，与路径无关，因此可以像重力一样引入电势能。单位正电荷在某点具有的电势能叫电势，两点间的电势差等于电场力把单位正电荷从一点移到另一点所做的功。

沿电场线方向电势逐渐降低，电场线与等势面处处垂直。匀强电场中，场强与电势差的关系可写成 U = Ed，d 是沿场强方向的距离。电势是相对量，电势差是绝对量，计算时要注意正负号。', 'physics', 'basic', '["电场","电势","电势差","电场线"]'::jsonb, 'wave', 2, '物理', 'senior-physics'),
  ('senior-physics-momentum-conservation', '动量守恒', '系统不受外力或合外力为零时，总动量保持不变；碰撞与爆炸常可用它来求解。', '动量等于质量乘速度，是矢量；冲量等于力乘作用时间。由牛顿第二定律可以推出动量定理：合外力的冲量等于动量的变化。安全气囊通过延长时间来减小冲击力，用的就是这个道理。

对由多个物体组成的系统，内力总是成对出现、大小相等方向相反，对总动量的改变互相抵消。只要系统所受合外力为零，或内力远大于外力（如碰撞、爆炸的极短时间），系统总动量就守恒。

应用时先选系统、定正方向，再写出初末总动量相等的方程。动量是矢量，要带正负号运算。弹性碰撞同时满足动能守恒，非弹性碰撞有动能损失；完全非弹性碰撞后物体粘在一起，损失最大。', 'physics', 'advanced', '["动量","冲量","守恒定律","碰撞"]'::jsonb, 'force', 2, '物理', 'senior-physics'),
  ('physics-electromagnetic-induction', '电磁感应', '变化的磁场会在闭合回路中激起电流，发电机和无线充电都源于此。', '电磁感应说的是：穿过闭合回路的磁通量变化时，回路中会出现感应电动势，进而产生感应电流。磁通量可以简单理解为穿过回路的磁感线数量。磁铁靠近或远离线圈，都会让它改变。

这一现象由法拉第在 1831 年发现。感应电流的方向遵循楞次定律：它产生的磁场总是阻碍原磁通量的变化。推着磁铁靠近线圈时会感到一股“抵抗”的力，要得到电能就得克服它做功。

电磁感应是电力工业的基础。发电机让线圈在磁场中转动，把机械能变成电能；无线充电靠变化的磁场在接收线圈里感应出电流。恒定磁场不会让静止线圈持续产生电流，关键在于“变化”。', 'physics', 'advanced', '["电磁感应","法拉第","楞次定律","发电机"]'::jsonb, 'wave', 2, '物理', 'senior-physics'),
  ('physics-wave-frequency', '波与频率', '波把振动和能量传出去，频率决定它每秒起伏多少次。', '波是振动或扰动在空间中的传播。把石子丢进水里，水面起伏向外扩散，水本身却没有跟着一路跑远，传播出去的是振动的状态和能量。波每秒完成全振动的次数叫频率，单位是赫兹；相邻波峰之间的距离叫波长。

波速等于频率乘以波长。以声波为例，频率决定音调，频率越高声音越尖；振幅决定响度，振幅越大声音越响。可见光的频率从低到高大致对应从红到紫。

声波依靠介质的振动传播，在真空中无法传播；光属于电磁波，不需要介质，真空中的光速是已知最快的速度。理解频率和振幅各决定什么，就能读懂很多关于声音、光和无线通信的说法。', 'physics', 'basic', '["波动","频率","波长","振幅"]'::jsonb, 'wave', 1, '物理', 'senior-physics'),
  ('senior-biology-membrane-transport', '细胞膜与物质运输', '细胞膜以磷脂双分子层为骨架，不同物质进出细胞的方式与能量需求各不相同。', '细胞膜主要由磷脂双分子层和蛋白质组成，磷脂头部朝向两侧的水，尾部相对排列在中间。这层结构把细胞与外界隔开，同时允许水、氧气、二氧化碳等小分子自由扩散通过，体现选择透过性。

物质跨膜运输有几种方式。自由扩散和协助扩散都顺浓度梯度进行，不消耗细胞代谢产生的能量，合称被动运输，其中协助扩散需要转运蛋白。主动运输逆浓度梯度进行，需要载体蛋白并消耗能量，如根细胞吸收矿质离子。

大分子和颗粒物通过胞吞、胞吐进出，过程依赖膜的流动性，也消耗能量。细胞通过控制膜上转运蛋白的种类和数量，维持内部成分稳定，这是细胞膜功能的重要体现。', 'biology', 'basic', '["细胞膜","跨膜运输","主动运输","选择透过性"]'::jsonb, 'cell', 1, '生物', 'senior-biology'),
  ('senior-biology-segregation-law', '基因的分离定律', '一对等位基因在形成配子时彼此分开，分别进入不同配子，这就是分离定律。', '孟德尔用纯种高茎与矮茎豌豆杂交，子一代全是高茎；自交后，子二代高茎与矮茎的数量比接近三比一。他提出，性状由遗传因子控制，体细胞中成对存在，一个来自父方，一个来自母方。

形成配子时，成对的遗传因子彼此分离，分别进入不同配子，所以杂合子产生两种比例相等的配子，受精时雌雄配子随机结合。遗传图解中，DD 与 dd 杂交得 Dd，自交后基因型比 1∶2∶1，表现型比 3∶1。

分离定律适用于有性生殖生物、核基因控制的一对相对性状。测交让杂合子与隐性纯合子交配，后代出现一比一比例，可验证这个解释。理解配子形成时的分离，是分析遗传题的关键。', 'biology', 'basic', '["分离定律","等位基因","孟德尔","遗传规律"]'::jsonb, 'dna', 2, '生物', 'senior-biology'),
  ('senior-biology-energy-flow', '生态系统的能量流动', '能量沿食物链逐级传递，每一级都有大量散失，只有一小部分流到下一营养级。', '太阳光被生产者固定后，能量进入生态系统，沿食物链和食物网逐级传递。输入生态系统的总能量是生产者固定的太阳能。每个营养级的生物都通过呼吸消耗能量，一部分随遗体、粪便流向分解者。

每一环节都有大量能量以热能形式散失，能量在相邻两个营养级之间的传递效率通常只有百分之十到百分之二十。所以食物链一般不超过四五个营养级：越往上，可获得的能量越少。

把各营养级同化的能量按顺序排列，可画出能量金字塔，它通常上窄下宽，不会倒置。能量流动是单向的、逐级递减的，不能循环利用；碳、氮等物质则在生物群落与无机环境之间循环。', 'biology', 'advanced', '["生态系统","能量流动","营养级","能量金字塔"]'::jsonb, 'leaf', 2, '生物', 'senior-biology'),
  ('biology-dna-gene', 'DNA 与基因', 'DNA 像一本说明书，基因是其中能指导合成蛋白质的段落。', 'DNA 是大多数生物储存遗传信息的分子，多呈双螺旋结构，碱基按 A 与 T、C 与 G 配对。基因是 DNA 上的一段序列，其顺序决定制造哪些蛋白质，或调控其他基因。

真核生物的 DNA 主要在核内，与蛋白质结合成染色体。遗传信息先转录成 RNA，再翻译成蛋白质，这被称为中心法则。不过基因并非决定一切：表达还受环境影响，许多性状由多个基因控制。

人类大部分 DNA 并不编码蛋白质，不少序列调控基因表达。人与人的序列高度相似，正是微小差异与环境造就了个体间的不同。基因检测能提供线索，却无法凭一两个基因预言全部。', 'biology', 'basic', '["遗传信息","基因表达","双螺旋","中心法则"]'::jsonb, 'dna', 1, '生物', 'senior-biology'),
  ('biology-natural-selection', '自然选择', '适应环境的个体留下更多后代，有利的变异便在种群中增多。', '自然选择是演化的重要机制。同一物种的个体之间本来就存在可遗传的差异。资源有限时，更适应环境的个体往往留下更多后代，相关基因在种群中逐渐变多。

变异不是“按照需要”产生的，而是随机出现，再被环境筛选。细菌抗药性就是例子：少数细菌原本就带抗性变异，用药后敏感细菌被大量杀死，抗性细菌反而获得空间并大量繁殖。

“适者生存”的“适”指适应特定环境，而非强壮或聪明；环境改变后，优势也可能变成负担。自然选择作用于个体，改变的却是整个种群的特征分布，通常很缓慢。人工选择则按人类偏好筛选，狗和农作物品种多样就是这样来的。', 'biology', 'basic', '["自然选择","演化","遗传变异","抗药性"]'::jsonb, 'dna', 1, '生物', 'senior-biology'),
  ('senior-chemistry-reaction-rate', '化学反应速率', '化学反应速率用单位时间内浓度的变化表示，受到浓度、温度和催化剂的影响。', '化学反应速率用单位时间内反应物浓度减少量或生成物浓度增加量表示，单位常写作摩尔每升每秒。比如某物质浓度十秒内增加零点五摩尔每升，平均速率就是零点零五摩尔每升每秒。

反应快慢取决于单位体积内活化分子的数目和有效碰撞频率。增大反应物浓度、升温、增大固体表面积、使用合适催化剂，一般都能加快反应。升温让更多分子获得足够能量，催化剂则降低活化能。

速率是平均量，随反应进行，反应物浓度下降，速率逐渐减小。比较不同物质的速率时，要除以各自的化学计量数。速率只说明反应快慢，不说明进行到什么程度，也不表示平衡位置。', 'chemistry', 'basic', '["反应速率","浓度","催化剂","活化能"]'::jsonb, 'flask', 1, '化学', 'senior-chemistry'),
  ('senior-chemistry-redox', '氧化还原反应', '反应中有电子转移或化合价升降的，就是氧化还原反应；氧化与还原同时发生。', '判断氧化还原反应，关键看元素化合价有无变化。化合价升高的元素失去电子，被氧化；化合价降低的元素得到电子，被还原。两者同时发生，得失电子总数相等，氧化剂与还原剂同时存在。

常见氧化剂有氧气、氯气、高锰酸钾等，容易得到电子；常见还原剂有金属、氢气、一氧化碳等，容易失去电子。如氢气还原氧化铜，氢从零价升到正一价，铜从正二价降到零价。

氧化性、还原性的强弱取决于得失电子的难易程度，而不是多少。配平氧化还原方程式时，先看化合价升降，让升降总数相等，再配平其他原子。它也是原电池、电解等电化学过程的基础。', 'chemistry', 'basic', '["氧化还原","电子转移","化合价","氧化剂"]'::jsonb, 'atom', 1, '化学', 'senior-chemistry'),
  ('senior-chemistry-equilibrium', '化学平衡与平衡移动', '可逆反应达到平衡时正逆速率相等、浓度不变；改变条件会让平衡发生移动。', '有些反应既能正向也能逆向进行，叫可逆反应。开始时正反应占优势；随着反应进行，正反应速率下降、逆反应速率上升；两者相等时，各物质浓度不变，反应达到化学平衡。

平衡是有条件的。改变浓度、压强或温度，平衡会向减弱这种改变的方向移动，这就是勒夏特列原理。例如增大反应物浓度，平衡正向移动；对气体体积减小的反应，增大压强使平衡向分子数减少的方向移动。

使用时注意：它适用于已达平衡的可逆反应，只能判断移动方向，不能判断程度和快慢。催化剂同等程度加快正逆反应，不改变平衡状态，但能缩短达到平衡的时间。分析时先写方程式，看清各物质状态。', 'chemistry', 'advanced', '["化学平衡","勒夏特列原理","平衡移动","可逆反应"]'::jsonb, 'balance', 2, '化学', 'senior-chemistry'),
  ('chemistry-chemical-bond', '化学键', '原子通过得失或共享电子结合，形成离子键、共价键和金属键。', '化学键是原子间强烈的相互作用。离子键靠电子得失：金属原子失电子，非金属原子得电子，变成正负离子后靠静电吸引，如氯化钠。共价键靠共享电子对，如水分子。金属键靠金属原子交出价电子形成电子海，所以金属能导电、易延展。

成键方式与最外层电子数和电负性有关。电负性相差大时易形成离子键，相差不大时往往形成共价键；电负性差异还会让化学键带极性，使分子一端偏正、另一端偏负。

键的强弱不等于熔沸点高低。石墨层内的共价键很强，但层间作用较弱，所以容易滑动；水分子内是共价键，分子间还有更弱的氢键。决定物质宏观性质的常是分子间作用力。', 'chemistry', 'basic', '["化学键","离子键","共价键","金属键"]'::jsonb, 'atom', 1, '化学', 'senior-chemistry'),
  ('chemistry-periodic-law', '元素周期律', '元素性质随质子数递增呈周期性变化，周期表是它的地图。', '元素周期律说的是：元素性质随质子数递增，呈现周期性变化。1869 年，门捷列夫按相对原子质量排列已知元素，发现性质按一定间隔重复出现，还在表中留下空位，预测了未知元素的性质，后来不少被证实。

现代周期表按质子数排列：电子层数相同的元素在同一横行，即周期；最外层电子数相近的元素在同一纵列，即族。同一族元素化学性质相似，例如卤素易得电子，碱金属易失电子。

同一周期从左到右，原子半径总体减小，金属性减弱、非金属性增强；同一主族从上到下，原子半径增大，金属性增强。根源是核电荷数与电子层数的变化。周期表能预测元素性质。', 'chemistry', 'advanced', '["元素周期律","周期表","门捷列夫","同族性质"]'::jsonb, 'periodic', 2, '化学', 'senior-chemistry'),
  ('senior-earth-kepler-laws', '开普勒行星运动定律', '行星绕太阳沿椭圆轨道运行，遵循开普勒三定律，成为万有引力定律的基石。', '行星绕太阳公转，卫星绕行星运动。开普勒根据观测总结出三条定律：行星轨道是椭圆，太阳位于其中一个焦点上；行星与太阳的连线在相等时间内扫过相等面积；公转周期的平方与轨道半长轴的立方成正比。

第二条定律意味着行星离太阳越近运动越快，越远越慢。地球在近日点附近速度较大，远日点附近较小，这与机械能守恒一致。第三条定律把行星的周期与轨道大小联系起来。

牛顿证明，使行星做椭圆运动的是指向太阳的引力，引力大小与两物体质量乘积成正比、与距离平方成反比。开普勒定律描述怎样运动，万有引力定律解释原因。人们用同样规律计算卫星和探测器轨道。', 'earth', 'basic', '["开普勒定律","行星运动","椭圆轨道","万有引力"]'::jsonb, 'moon', 2, '天文与地球', 'senior-earth'),
  ('senior-earth-rock-cycle', '岩石循环', '岩浆、沉积物和变质岩不断相互转化，构成岩石循环，也记录着地表环境的变化。', '岩浆在地下深处或喷出地表后冷却凝固，形成岩浆岩，如花岗岩和玄武岩。岩石露出地表后经风化、侵蚀、搬运和堆积，变成松散沉积物；沉积物压实、胶结，形成沉积岩，如砂岩和石灰岩，其中常保存化石。

已有岩石受高温高压作用，成分和结构改变，形成变质岩，如石灰岩变成大理岩、页岩变成板岩。岩石被深埋后重新熔融成岩浆，又回到循环起点；这些过程既有内力作用，也有外力作用。

岩石循环不是单向的路：同一类岩石可来自不同途径，也能转化为多种形态。它让碳、硅等元素在各圈层间缓慢迁移，也记录了地壳运动的历史。认识岩石成因有助于找矿和判断地质构造。', 'earth', 'basic', '["岩石循环","岩浆岩","沉积岩","变质岩"]'::jsonb, 'earth', 1, '天文与地球', 'senior-earth'),
  ('senior-earth-atmospheric-circulation', '大气环流与气候', '冷热不均与地球自转共同驱动三圈环流，形成气压带和风带，进而影响各地气候。', '赤道受热多，空气上升，近地面形成低气压；两极冷却下沉，形成高气压。冷热不均引起的大气运动叫热力环流。地转偏向力让气流偏转，南北半球各形成三个环流圈。

三圈环流在近地面形成七个气压带、六个风带：赤道附近为赤道低气压带，南北纬三十度为副热带高气压带，南北纬六十度为副极地低气压带，两极为极地高气压带。信风带、西风带、极地东风带相间分布。

气压带、风带随太阳直射点移动，形成季风、地中海气候、热带草原气候等类型。分析气候要综合纬度、环流、海陆位置、地形、洋流等因素；单看气温或降水不足以判断气候。', 'earth', 'advanced', '["大气环流","三圈环流","气压带","风带","气候"]'::jsonb, 'wave', 2, '天文与地球', 'senior-earth'),
  ('senior-economics-price-elasticity', '需求价格弹性', '需求价格弹性衡量需求量对价格变化的敏感度，也决定涨价能否增加总收益。', '需求价格弹性是需求量变动百分比与价格变动百分比之比，衡量消费者对价格的敏感程度。价格小幅下降就带来需求量大增，说明富有弹性；价格变化而需求量几乎不变，则缺乏弹性。食盐、药品缺乏弹性，旅游、餐饮较有弹性。

弹性与定价关系密切。富有弹性时，降价使总收益增加；缺乏弹性时，涨价反而增加总收益。判断时看替代品多少、是否必需品、占预算比重和时间长短。

弹性也帮助理解税负：需求越缺乏弹性，消费者承担的税负往往越高；供给越缺乏弹性，生产者承担得越多。政府制定价格管制、分析市场反应时都会考虑弹性。弹性是相对变化的比例，不是绝对数量。', 'economics', 'basic', '["需求弹性","价格","总收益","定价"]'::jsonb, 'supply', 2, '经济与决策', 'senior-economics'),
  ('senior-economics-externalities-public-goods', '外部性与公共物品', '活动带给旁观者未计入价格的好处或代价，叫外部性；公共物品常面临搭便车。', '工厂排污让下游居民受损，种树让周边居民受益，这些影响未计入价格，叫外部性。带来额外成本是负外部性，带来额外收益是正外部性。私人决策只考虑自身成本收益，负外部性活动常过多，正外部性活动常不足。

解决外部性可用征税、补贴、排放标准或明确产权，让行为人面对接近社会成本的激励。公共物品有两个特征：一人使用不影响别人，且难排除不付费者，如路灯、国防、干净空气。

不用付费也能享用，人们便倾向搭便车，导致公共物品供给不足；过度使用公共资源还可能造成公地悲剧。政府提供公共物品或实行收费、配额管理。评价政策要看能否激励相容、成本更低。', 'economics', 'basic', '["外部性","公共物品","搭便车","市场失灵"]'::jsonb, 'balance', 2, '经济与决策', 'senior-economics'),
  ('senior-economics-game-theory', '博弈与纳什均衡', '每个人选择时都要考虑他人，纳什均衡指无人愿意单方面改变策略的局面。', '有些决策的结果取决于自己和别人的选择，这类情境可用博弈描述。参与人、可选策略和收益是博弈的基本要素。分析时假设每个人理性，会在给定他人选择时选最有利的策略。

纳什均衡指这样的策略组合：他人策略不变时，任何一方单独改变策略都不会更好。囚徒困境是经典例子：两人都坦白，结果都不如都抵赖；但只要对方不改变，单方面改成抵赖会更糟，所以坦白成为均衡。

纳什均衡不一定是整体最好的结果，只说明个体没有单方面偏离动机。现实可能有多个均衡，需要沟通、承诺或规则协调。重复交往、声誉和惩罚机制可促成合作，也可用来分析价格战与公共资源问题。', 'economics', 'advanced', '["博弈论","纳什均衡","囚徒困境","策略选择"]'::jsonb, 'logic', 2, '经济与决策', 'senior-economics'),
  ('senior-learning-memory-strategies', '记忆策略与精细加工', '新知识只有经过有意义的加工，与已有经验建立联系，才更容易被记住和提取。', '记忆要先编码、储存，再提取，并非把信息原样塞进头脑。只是反复默读，编码较浅，过一两天就难回忆；若能用自己的话解释、举例、联系旧知识，记忆会牢固得多。这种深度加工叫精细加工。

常用方式有：给概念编例子；用类比把陌生知识连到熟悉事物；读完后合上书复述要点；问它和前面学的有什么关系。把零散内容整理成框架、画成联系图，也有助于减轻工作记忆的负担。

组织也是一种加工：把知识按主题归类、列出层级、比较异同，能让零散信息有条理。图文结合、自己画示意图，能多留提取线索。加工要围绕理解，而不是硬编离奇故事；只有真实联系，策略才省力。', 'learning', 'basic', '["记忆策略","精细加工","组织与编码","自我解释"]'::jsonb, 'memory', 2, '学习与心理', 'senior-learning'),
  ('senior-learning-focus-attention', '专注与注意控制', '专注是有选择地投入注意并抑制干扰；减少切换、设计环境，比单靠意志更有效。', '注意像一束聚光灯，同一时刻只能照亮有限信息。专注是主动选择看什么、抑制无关刺激，而非绷紧注意力。大脑在任务间切换时要重新加载规则和目标，切换成本会让人很忙却没做多少事。

想更专注，可从减少干扰入手：手机放到另一房间，关闭不必要通知，桌上只留当前任务材料。把任务拆成有明确终点的小段，配合短休息，比长时间硬撑更容易坚持。任务越具体，开始时的阻力越小。

挑战略高于能力、目标清晰且有及时反馈时，人容易进入心流状态。但注意资源会疲劳，睡眠不足、情绪困扰和持续多任务都会削弱控制力。规律作息、一次只做一件事，是可靠基础。', 'learning', 'basic', '["专注","注意控制","任务切换","心流"]'::jsonb, 'focus', 2, '学习与心理', 'senior-learning'),
  ('senior-learning-stress-performance', '压力与学习表现', '压力并非越低越好：唤醒水平适中时表现通常最佳，过高或过低都会影响发挥。', '面对考试，人会出现心跳加快、手心出汗等反应，这是身体的唤醒状态。研究发现，唤醒水平与任务表现大致呈倒 U 形关系：太低容易分心，太高会思路混乱，中等程度最有利于发挥。

任务难度不同，最佳唤醒水平也不同。简单任务需要较高唤醒；复杂的理解和推理任务，更适合在相对平静的状态下完成。所以考试前一味加压或完全不当回事，都不是好办法。

调节压力有几条路径：把“我必须考好”换成“我先把会做的题做好”，避免把结果想得过于严重；考前用深呼吸、规律作息稳住状态；平时通过模拟练习熟悉流程。若焦虑长期影响睡眠和学习，应求助老师或专业人员。', 'learning', 'advanced', '["压力","考试焦虑","唤醒水平","情绪调节"]'::jsonb, 'focus', 2, '学习与心理', 'senior-learning'),
  ('learning-forgetting-curve', '遗忘曲线', '学过的内容会先快后慢地淡忘，及时复习能明显减缓遗忘。', '遗忘曲线描述的是记忆随时间流逝而减弱的过程。心理学家艾宾浩斯在十九世纪用无意义音节做实验，发现刚学完时遗忘最快，之后逐渐变慢：不复习的话，很多内容会在最初一段时间迅速淡忘。

不过，它不是适用于所有人的统一公式。无意义音节很难与已有知识建立联系，遗忘得更快；有意义的材料、带情绪的事件和反复使用的技能，保持时间会长得多。遗忘也不全是坏事，它能帮我们筛掉无关信息。

对学习而言，最有价值的启示有两点：一是及时复习，在快要忘记时重新回忆，比一次性长时间重复更有效；二是用主动回忆和间隔安排来加固记忆。睡个好觉也有帮助。', 'learning', 'basic', '["遗忘曲线","艾宾浩斯","记忆","及时复习"]'::jsonb, 'memory', 1, '学习与心理', 'senior-learning'),
  ('learning-spaced-repetition', '间隔重复', '把复习分散到逐渐拉长的时间间隔里，比集中突击记得更久。', '间隔重复是把复习分散到不同时间点，并随记忆变牢逐渐拉长间隔。集中突击能在短期取得不错成绩，但遗忘也快；间隔重复在快要忘记时重新提取，记忆保持时间会明显延长。

为什么有效？记忆模糊时，主动回想需要更多努力，这种费力的提取会强化记忆痕迹；连续重复同一内容时，大脑觉得太熟悉，往往只是“我早已记住”的错觉。搭配自测，效果通常比单纯重读更好，这就是测试效应。

实用做法是制作问答卡片，按答对拉长间隔、答错缩短间隔的规则复习；同时把不同主题穿插练习，避免只熟悉一种顺序。它适合记单词、公式和概念，但技能仍要配合实际练习。', 'learning', 'basic', '["间隔重复","主动回忆","测试效应","记忆卡片"]'::jsonb, 'memory', 1, '学习与心理', 'senior-learning'),
  ('learning-deliberate-practice', '刻意练习', '没有目标的重复只是熟练，刻意练习要有明确目标、反馈和针对性。', '刻意练习是一种有明确目标、高度专注、能获得及时反馈的练习方式。它不是重复已经会的东西，而是针对薄弱环节设计任务，比如弹琴时放慢速度专练某段指法。心理学家艾利克森研究专家成长时提出这一概念，强调质量比时长更关键。

它要求目标具体且略有难度，能让人走出舒适区；注意力集中；有及时反馈，知道哪里做对、哪里做错；并能反复调整。最好有教练指导，帮助发现自己看不到的问题。

流行的“一万小时法则”是对艾利克森研究的简化转述，他本人并不认为凑够时长就能成为专家。对普通人来说，把大目标拆成小技能、专注练习并定期复盘，就能扎实进步。', 'learning', 'basic', '["刻意练习","反馈","舒适区","一万小时法则"]'::jsonb, 'focus', 1, '学习与心理', 'senior-learning'),
  ('senior-tech-network-layers', '计算机网络的分层', '网络通信分成多层，每层专注一类任务，依靠协议协作，让复杂系统实现分工。', '网页访问要经过很多环节：浏览器发出请求，数据拆成数据包，经路由转发到服务器。为说清复杂过程，人们把网络功能分层，每层只解决一类问题，并向上层提供服务。常见的是五层结构：物理层、数据链路层、网络层、传输层、应用层。

物理层在介质上传输比特；数据链路层把数据组成帧，处理相邻设备传递；网络层用 IP 地址寻址选路；传输层用 TCP 或 UDP 实现端到端通信；应用层对应网页、邮件、域名解析等。

分层的好处是各管一段：换网线或无线技术，不必重写浏览器；发送时数据逐层加首部，接收时逐层拆开。理解封装与拆封，是排查网络故障和读懂协议的基础。', 'tech', 'basic', '["计算机网络","协议分层","TCP/IP","数据包"]'::jsonb, 'binary', 2, '计算机与逻辑', 'senior-tech'),
  ('senior-tech-recursion-enumeration', '枚举与递归', '枚举逐一检验所有可能，递归把问题化为同类小问题，二者都是常见的算法思路。', '枚举很直接：把所有可能情况一一列出，逐个检验，保留符合条件的答案。比如找三位数的水仙花数，遍历一百到九百九十九，检查各位数字立方和是否等于它本身。它清晰但运算量大。

递归把大问题化成同结构的小问题：先规定能直接得到答案的基本情形，再用更小规模的结果构造解。计算阶乘时，n 的阶乘等于 n 乘 n 减一的阶乘，n 等于一时答案为 1。程序层层调用，碰到基本情形再返回。

写递归要保证每次调用向基本情形靠近，否则无限递归。递归让代码简洁，但调用占用栈空间，过深会溢出；有些问题用循环或递推更省资源。两者结合，可搜索排列、组合等问题的解。', 'tech', 'basic', '["枚举","递归","算法思想","分治"]'::jsonb, 'binary', 2, '计算机与逻辑', 'senior-tech'),
  ('senior-tech-propositional-logic', '命题逻辑与真值表', '用与或非等联结词组合命题，真值表列出各种真假情况，可检验推理是否有效。', '命题是能判断真假的陈述句，用字母 p、q 表示，如“今天下雨”。用非、且、或、如果……那么等联结词，可把简单命题组合成复合命题。其真假由组成部分的真假和联结词决定。

真值表列出所有真假组合。p 且 q 只在两者都真时为真；p 或 q 只要一真即为真；非 p 与 p 真假相反；如果 p 那么 q 只在 p 真而 q 假时为假。它还能检验等价，如非（p 且 q）等价于非 p 或非 q。

真值表还可检验推理：把前提、结论写成公式，若不存在前提全真而结论为假的情况，推理就有效。它把含糊的和、或者变成精确对象，也用于电路设计和程序条件判断。日常论证还要考虑前提是否真实。', 'tech', 'advanced', '["命题逻辑","真值表","逻辑联结词","等价"]'::jsonb, 'logic', 2, '计算机与逻辑', 'senior-tech'),
  ('tech-syllogism', '三段论', '从两个前提出发得出结论，形式有效且前提为真，结论才可靠。', '三段论是一种经典的演绎推理形式，由两个前提推出一个结论。比如：所有人都会死，苏格拉底是人，所以苏格拉底会死。第一个前提给出一般规则，第二个前提把对象归入规则，结论再把它应用到对象上。

但三段论并非怎么拼都行。推理是否成立看形式，前提是否可靠看内容。例如“所有猫都是动物，所有狗都是动物，所以所有狗是猫”，前提为真，结论却明显错误，问题在于中项“动物”没有把猫和狗恰当联系起来。

三段论有效，只保证前提为真时结论必真，并不保证前提本身为真。既有效又前提为真的论证才叫可靠。争论中既要检查形式，也要审查前提和隐藏假定。', 'tech', 'advanced', '["三段论","演绎推理","有效性","可靠性"]'::jsonb, 'logic', 2, '计算机与逻辑', 'senior-tech'),
  ('tech-logical-fallacies', '常见逻辑谬误', '识别诉诸人身、以偏概全等常见谬误，帮我们看清论证里的漏洞。', '逻辑谬误是论证中看似有理、实则不成立的说法。比如诉诸人身：不讨论观点而攻击提出者；稻草人：歪曲对方立场，使其更易反驳；虚假两难：把复杂问题简化成非此即彼。它们情绪饱满，却绕开真正的问题。

另一类与因果和证据有关。以偏概全是用很少的个例推出普遍结论；滑坡论证是断言一连串后果必然发生却不给证据；事后归因是把先后出现当成因果。还有诉诸权威、从众、循环论证等，共同点是听着有理，理由却不足。

识别谬误时，先弄清对方的主张和理由，再检查有无隐藏假定、证据是否相关。指出谬误不等于结论一定错误，只是论证还不足以支持结论。', 'tech', 'basic', '["逻辑谬误","以偏概全","诉诸人身","批判性思维"]'::jsonb, 'logic', 1, '计算机与逻辑', 'senior-tech'),
  ('uni-math-limits-continuity', '极限与连续', '用「无限趋近」描述函数的变化趋势，并由此理解连续与近似计算。', '极限研究自变量无限趋近某个值时，函数值趋向的数，而不必真的取到该点。比如 x 趋近 0 时，sin x 除以 x 的比值趋近于 1，尽管在 0 处该式没有定义。它把「越来越接近」变成可计算的语言，是微积分的基础。

函数在一点连续，要求极限存在、函数值存在且相等，直观上图像在该点没有断裂。闭区间上的连续函数必有最大值与最小值，也能取到两端点间的每个值。

连续性是近似方法的依据：二分法求根，靠的是连续函数变号后区间内必有零点；用切线或多项式近似，也要先确认它足够光滑。判断间断点，常看极限是否存在、是否等于函数值。', 'math', 'basic', '["极限","连续","微积分基础","零点定理"]'::jsonb, 'wave', 1, '数学与统计', 'uni-math'),
  ('uni-math-derivative-optimization', '导数与优化', '用导数刻画瞬时变化率，并通过驻点与端点比较求函数的最优值。', '导数刻画函数在某一点的瞬时变化率，几何上是切线的斜率，物理上常对应速度。若函数在一点可导且取到极值，导数通常为零，这是求极值的出发点。

求最值时，先找导数为零的驻点和导数不存在的点，再根据导数符号的变化或二阶导数判断极大值与极小值。实际问题是闭区间上的最值，还要把端点的函数值一并比较。

优化思想在工程与经济中很常见：给定成本让产量最大，或给定强度让自重最小，都可以化为建立函数、求导、判极值、比端点的步骤。若变量受约束，可用拉格朗日乘数把约束并入统一条件，再回到驻点分析。', 'math', 'basic', '["导数","极值","最优化","驻点"]'::jsonb, 'growth', 1, '数学与统计', 'uni-math'),
  ('uni-math-matrix-transformation', '矩阵与线性变换', '用矩阵统一表示线性变换与方程组，并借特征值把握变换的不变方向。', '矩阵是按行排列的数表，既能表示线性方程组，也能表示把向量变成另一个向量的线性变换。矩阵乘法对应变换的依次施行，旋转、缩放、投影和剪切都能用矩阵写出。

线性变换保持加法与数乘，因此只需看它如何作用于基向量。解线性方程组时，行消元把系数矩阵化为阶梯形；方阵可逆时，方程组有唯一解，变换也能完全还原。

若一个非零向量经过变换后方向不变、只被拉伸或压缩，它就是特征向量，伸缩倍数就是特征值。这一想法把多次变换化归为沿几个方向的伸缩，在振动分析、数据降维和稳定性判断中广泛使用。', 'math', 'basic', '["矩阵","线性变换","特征值","线性方程组"]'::jsonb, 'binary', 1, '数学与统计', 'uni-math'),
  ('uni-math-hypothesis-testing', '假设检验', '先设原假设，再用样本数据判断它是否与观测矛盾的一套统计程序。', '假设检验先提出原假设与备择假设，例如新工艺的平均产量不高于旧工艺，还是确实更高。随后在假定原假设成立的前提下，计算样本结果乃至更极端结果出现的概率，即 p 值。

若 p 值小于事先设定的显著性水平，就认为样本与假设矛盾，拒绝原假设；否则只能说证据不足，不能断言原假设为真。判断会出错：把真实的无差异判成有差异叫第一类错误，把真实的差异漏掉叫第二类错误。

检验结论依赖样本量与设计，小样本下不显著不代表效应不存在。报告时除显著性外，还应给出效应大小与置信区间，让读者看到差异有多大、估计有多不确定。', 'math', 'advanced', '["假设检验","显著性水平","p值","两类错误"]'::jsonb, 'probability', 2, '数学与统计', 'uni-math'),
  ('math-bayes', '贝叶斯定理', '新证据出现后，原来的判断该改多少？贝叶斯定理给出一种算法。', '贝叶斯定理讲的是：拿到新证据后，怎样修正判断。它把“事情原本有多大的可能”和“如果事情为真，这份证据有多容易出现”结合起来，得到新的概率。公式写作 P(A|B) = P(B|A)P(A) / P(B)。

最容易被忽略的是基础概率。假设一种病每一千人里约有一人患病，检测对患者灵敏度为九成九，对健康人有百分之一的假阳性。一千人里会查出十来个阳性，真正患病的却只有一人左右。所以阳性不等于确诊。

越少见的病，阳性结果越可能是误报；证据越有区分度，判断改变得越多。贝叶斯思维不是固执或轻信，而是随新信息调整判断。', 'math', 'advanced', '["贝叶斯定理","条件概率","基础概率","概率更新"]'::jsonb, 'probability', 2, '数学与统计', 'uni-math'),
  ('math-compound-interest', '复利与指数增长', '利息也会生利息，这就是复利；它的力量来自持续的时间。', '复利说的是“利息也能生利息”。假设把 1000 元存入年利率 10% 的账户，第一年变成 1100 元；第二年按 1100 元计息，变成 1210 元，而不是 1200 元。时间越长，多出的部分越明显。

线性增长每次加固定的量，指数增长每次乘以一个大于一的倍数：开始慢，后来突然显得很快。“72 法则”是常用估算：用 72 除以年化收益率，约等于本金翻倍的年数。

复利也适用于债务和通胀，并受利率变化、税费等干扰。值得重视的是两条：收益率要稳定，时间要够长。也正因为后期增长惊人，任何“保证高收益”的承诺都值得警惕。', 'math', 'basic', '["复利","指数增长","时间价值","翻倍效应"]'::jsonb, 'growth', 1, '数学与统计', 'uni-math'),
  ('uni-physics-kinematics-dynamics', '运动学与动力学', '用位置、速度、加速度描述运动，再由牛顿定律分析物体受力后的运动。', '运动学描述物体怎样运动，用位置、速度和加速度刻画：速度是位置的变化率，加速度是速度的变化率。匀变速直线运动中速度随时间均匀增减，抛体运动可分解为水平匀速与竖直匀变速两个方向。

动力学追问运动的原因，核心是牛顿第二定律：物体所受合力等于质量乘加速度，方向与合力一致。分析时先选定研究对象、画出受力图，再沿合适方向列方程。

受力较复杂时，动量定理与动能定理提供了绕过瞬时细节的路径。碰撞问题常利用动量守恒，落体与斜面问题常用能量关系；关键是把外力、初末状态与过程条件分清楚。', 'physics', 'basic', '["运动学","牛顿第二定律","受力分析","动力学"]'::jsonb, 'force', 1, '物理与工程', 'uni-physics'),
  ('uni-physics-circuit-analysis', '电路分析', '围绕电流、电压与功率，用基尔霍夫定律和等效化简分析电路。', '电路分析先明确电流、电压和功率：电流是单位时间通过的电荷量，电压是单位电荷的电势能差，元件功率等于电压与电流的乘积。电源提供能量，电阻消耗能量，电容与电感可以储存能量。

基尔霍夫两条定律是分析基础：节点处电流代数和为零，回路上电压降代数和为零，分别对应电荷守恒与能量关系。串联分压、并联分流，混联电路可逐步等效成单一电阻；复杂网络可列节点方程或回路方程求解。

实际元件的电压电流关系常是非线性的，但在小范围内可用切线近似，把二极管等元件看作电阻或电源做小信号分析。结果还要检查功率是否平衡、元件是否过载。', 'physics', 'basic', '["电路","基尔霍夫定律","电压电流","等效电阻"]'::jsonb, 'wave', 1, '物理与工程', 'uni-physics'),
  ('uni-physics-stress-strain', '应力与应变', '描述材料内部受力与变形的两个基本量，并用弹性模量联系起来。', '应力描述材料内部单位面积所受的内力，分正应力与切应力：前者垂直于截面，后者平行于截面。应变描述相对变形：正应变是长度增量与原长之比，切应变衡量角度畸变，二者都消去了原尺寸的影响。

在线弹性范围内，正应力与正应变成正比，比例系数是弹性模量，即胡克定律。典型韧性金属的拉伸曲线依次呈线弹性、屈服、强化与颈缩；屈服强度标志材料开始明显塑性变形。

梁的弯曲很常见：横截面上应力沿高度线性分布，离中性轴越远应力越大，所以常把材料布置在远离中性轴处，以提高抗弯能力。设计时要同时检查强度与刚度，避免断裂和过大变形。', 'physics', 'basic', '["应力","应变","弹性模量","材料力学"]'::jsonb, 'balance', 1, '物理与工程', 'uni-physics'),
  ('uni-physics-thermodynamics-entropy', '热力学与熵', '以能量守恒与熵增两条定律，解释热、功与自发过程的方向。', '热力学第一定律把热量、功和内能的变化联系起来：系统内能的增量等于吸收的热量减去对外做的功。气体等温、等容、等压过程中的吸热与做功各不相同，但总量都服从这一关系。

第二定律指出孤立系统的熵不会减少，这给出了过程的方向：热量不会自发从低温物体传向高温物体，摩擦生热却容易发生。熵与系统微观状态数的对数成正比，无序程度越高，熵越大。

热机把热量部分转化为功，效率受卡诺循环限制，不可能达到百分之百；制冷机与热泵则消耗功把热量从低温处搬到高温处，用性能系数衡量。工程上正是靠这些界限判断热力方案是否可行。', 'physics', 'advanced', '["热力学","熵增","热机效率","卡诺循环"]'::jsonb, 'atom', 2, '物理与工程', 'uni-physics'),
  ('uni-biology-immune-response-vaccines', '免疫应答与疫苗', '免疫系统识别抗原、清除病原体并留下记忆的过程，以及疫苗的原理。', '免疫应答是机体识别并清除抗原的过程。先天免疫反应快、无特异性，依靠皮肤黏膜屏障、吞噬细胞与炎症；适应性免疫较慢但针对性强，通过抗体和 T 细胞识别特定抗原。

适应性免疫分为体液免疫与细胞免疫，前者靠 B 细胞产生抗体，后者靠 T 细胞清除被感染细胞。应答结束后会留下记忆细胞，再次遇到同一抗原时反应更快更强，这也是感染后常能长期免疫的原因。

疫苗利用这一记忆机制：用灭活或减毒的病原体、部分抗原刺激免疫系统，让人不发病也获得记忆。接种程序、个体差异和病原变异都会影响保护效果，所以加强针与毒株更新是常见做法。', 'biology', 'basic', '["免疫应答","抗体","记忆细胞","疫苗"]'::jsonb, 'flask', 1, '生命科学', 'uni-biology'),
  ('uni-biology-ecosystem-energy-flow', '生态系统与能量流动', '能量沿食物链逐级传递并大量耗散，生态系统因此形成营养级结构。', '生态系统的能量来自太阳，生产者通过光合作用把光能固定为化学能，再沿食物链传给消费者与分解者。每一营养级都把相当一部分能量用于呼吸、运动与散热，因此能流是单向的，不能循环利用。

相邻营养级之间，能量传递效率通常只有一成左右，这就是能量金字塔下宽上窄的原因。营养级越多，顶级消费者可获得的能量越少，所以食物链一般较短，顶级捕食者的种群规模也较小。

物质则不同，碳、氮、磷等在生物群落与无机环境之间循环，能量流动与物质循环彼此耦合。人类砍伐森林、排放污染物或改变水域，可能切断某个营养级，并通过食物链放大影响。', 'biology', 'basic', '["生态系统","能量流动","营养级","能量金字塔"]'::jsonb, 'leaf', 1, '生命科学', 'uni-biology'),
  ('uni-biology-gene-expression', '基因表达调控', '细胞决定何时、何地、表达多少基因的机制，使同一基因组产生不同细胞。', '同一个体的细胞携带相同基因组，却因表达调控分化为不同细胞。调控可发生在转录、转录后和翻译等层次，其中转录起始最常见：转录因子结合启动子或增强子，决定基因是否激活。

原核生物常用操纵子协调一串相关基因：乳糖操纵子在阻遏蛋白结合时关闭，乳糖存在时解除阻遏，使分解乳糖的酶按需产生。真核生物还通过组蛋白修饰和 DNA 甲基化改变染色质松紧，使某些基因长期沉默。

调控失衡与疾病相关：原癌基因过度激活或抑癌基因失活可能引起细胞异常增殖，环境因素也能通过表观遗传修饰改变基因活性。理解这些层次有助于解释发育、分化与用药反应。', 'biology', 'advanced', '["基因表达","转录调控","表观遗传","操纵子"]'::jsonb, 'dna', 2, '生命科学', 'uni-biology'),
  ('uni-biology-cell-signaling', '细胞信号转导', '细胞把外部信号经受体与胞内级联反应转换为特定生物学效应的过程。', '细胞信号转导是细胞感受外界信号并作出反应的过程。大多数激素、生长因子等水溶性信号分子不能直接穿过细胞膜，需要与膜上受体结合，触发胞内一系列蛋白质的活化与传递。

常见的传递方式包括 G 蛋白偶联受体、酶联受体和第二信使系统。信号每经过一级常被放大，使极低浓度的分子也能引起明显反应；同时存在负反馈与去敏机制，防止反应失控。

最终效应可能是改变代谢、启动或抑制基因表达、调节细胞增殖或凋亡。信号通路之间还会交叉对话，同一刺激在不同细胞中产生不同结果；许多药物正是通过阻断或模拟特定受体发挥作用。', 'biology', 'advanced', '["信号转导","受体","第二信使","信号放大"]'::jsonb, 'cell', 2, '生命科学', 'uni-biology'),
  ('uni-economics-market-structure', '市场结构', '按竞争程度划分的市场类型，决定企业的定价空间、利润与市场效率。', '市场结构按卖者数量、产品差异和进出壁垒划分。完全竞争下卖者众多、产品同质、信息充分，单个企业只能接受市价；垄断下只有一家卖者，可用产量影响价格，把价格定得较高。

现实中更常见的是垄断竞争与寡头：前者产品有差异、进入较自由，企业靠品牌与广告争夺顾客；后者只有少数几家大企业，彼此的行为会相互影响，价格战、合谋与进入阻止都可能出现。

市场结构影响效率与福利。竞争通常压低价格、促使企业创新，垄断则可能造成产量不足与无谓损失，但规模经济与研发投入又可能构成其存在的理由。各国因此用反垄断法审查合并与滥用支配地位的行为。', 'economics', 'basic', '["市场结构","完全竞争","垄断","寡头"]'::jsonb, 'supply', 1, '经济与管理', 'uni-economics'),
  ('uni-economics-game-theory', '博弈论基础', '研究多个决策者策略互动的数学工具，核心是预测均衡与解释合作困境。', '博弈论研究多个决策者在利益相互影响时如何选择策略。一个博弈包括参与者、可选策略和每种结果带来的收益；每个人做决定时，都要考虑别人会怎么想、怎么选。

纳什均衡是一组策略组合：给定别人的选择，任何人都没有动机单独改变自己的策略。囚徒困境中，双方各自选择占优策略，结果却比合作更差，说明个人理性并不必然带来集体最优。

分析时可用占优策略、重复剔除和逆向归纳求解，也可借助混合策略处理没有纯策略均衡的情形。现实中，重复交易、声誉、合同与惩罚机制能改变收益结构，促进合作。', 'economics', 'basic', '["博弈论","纳什均衡","囚徒困境","策略互动"]'::jsonb, 'logic', 1, '经济与管理', 'uni-economics'),
  ('uni-economics-accounting-bookkeeping', '会计基础与复式记账', '以会计恒等式为骨架，用借贷记账记录业务并汇总成财务报表。', '会计恒等式把企业资源与来源对应起来：资产等于负债加所有者权益，前者是拥有的经济资源，后者是债权人与所有者的索取权。每一笔业务发生后，等式两边仍须相等。

复式记账要求每笔业务至少在两个账户中登记，借方与贷方金额相等。资产增加记借方、减少记贷方，负债和所有者权益增加记贷方、减少记借方；收入与费用最终并入权益，影响当期利润。

期末把各账户汇总，编制资产负债表、利润表和现金流量表。资产负债表反映时点的财务状况，利润表反映一段期间的经营成果，现金流量表反映现金的来龙去脉；三者相互勾稽，可以检查账务是否自洽。', 'economics', 'basic', '["会计","复式记账","借贷记账","财务报表"]'::jsonb, 'balance', 1, '经济与管理', 'uni-economics'),
  ('uni-economics-corporate-finance', '公司金融基础', '研究企业如何筹资、投资与分配利润，以净现值和资本成本为决策尺度。', '公司金融关心三件事：钱从哪里来、投向哪里、赚到后如何分配。投资决策看净现值：把未来各期现金流按适当折现率折现，再减去初始投入；净现值为正才值得做，它与股东价值增加一致。

折现率反映资金的时间价值与风险，通常用加权平均资本成本衡量，权重来自债务与股权的市值。债务利息可抵税，能降低资本成本，但负债过多会加大财务困境风险，因此存在最优资本结构。

融资方式上，企业可在留存收益、借款与发行股票间权衡；分配政策上，现金股利与股票回购都把现金返还股东。代理问题提醒，管理层动机未必与股东一致，需靠董事会监督与激励合同约束。', 'economics', 'advanced', '["公司金融","净现值","资本结构","资本成本"]'::jsonb, 'growth', 2, '经济与管理', 'uni-economics'),
  ('economics-opportunity-cost', '机会成本', '选择一件事的代价，是放弃的其他选项中最有价值的那一个。', '经济学里的成本不只有花出去的钱，还包括机会成本，也就是为了做这件事而放弃的其他选择中，价值最高的那一个。比如周末看电影，代价除了票价，还有这几个小时本可用来学习或兼职的价值。

机会成本提醒我们，所谓“免费”往往只是成本换了一种形式。排队领赠品，付出的是时间；把钱放活期，放弃的是其他投资的回报。做决策时应比较全部收益和全部成本。

已经发生且无法收回的支出叫沉没成本，它不该影响当前决策。电影票已经买了，电影却很难看，继续看完并不会让票钱回来，反而搭上更多时间。', 'economics', 'basic', '["机会成本","沉没成本","决策","取舍"]'::jsonb, 'balance', 1, '经济与管理', 'uni-economics'),
  ('economics-supply-demand', '供需关系', '价格由供给和需求共同决定，涨价与降价又在反过来调节它们。', '价格和买卖数量相互影响。需求指消费者在不同价格下愿意且能够购买的数量，一般价格越高，需求量越少；供给指生产者愿意出售的数量，价格越高，供给量越大。两者相等时的价格叫均衡价格。

价格低于均衡水平时，需求大于供给，出现短缺，涨价压力随之而来；价格高于均衡水平时，供给大于需求，出现过剩，卖方会降价。这种调节让短缺或过剩逐渐缓解。

价格变化引起沿曲线的数量变化，而收入、技术、政策等变化会让整条曲线移动。现实中，垄断、信息不对称、外部性和政府管制都会让结果偏离完全竞争模型；比如房租限价短期帮助租客，长期可能减少房源。', 'economics', 'basic', '["供需关系","均衡价格","短缺","过剩"]'::jsonb, 'supply', 1, '经济与管理', 'uni-economics'),
  ('economics-marginal-utility', '边际效用', '每多得到一件，带来的满足感往往递减，这就是边际效用递减。', '效用是消费带来的满足感，边际效用是每多消费一单位带来的额外满足。口渴时第一杯水很解渴，第二杯仍舒服，第三杯就平淡。每多得到一件，新增满足往往递减，这叫边际效用递减。

总效用是每单位边际效用的累加。消费增加时，总效用先上升，边际效用为零时最大，继续消费可能下降。这也解释了水与钻石的悖论：水对生命极其重要，但水多，边际效用不高；钻石用处有限却稀少，边际效用反而高。

边际思维很有用。理性消费者会调整支出，让每一元钱带来的边际效用大致相等；商家定价、政府收税也要考虑边际激励。重要的不是总数多少，而是再增加一单位会怎样。', 'economics', 'advanced', '["边际效用","效用递减","总效用","边际思维"]'::jsonb, 'growth', 2, '经济与管理', 'uni-economics'),
  ('economics-inflation', '通胀与购买力', '物价持续上涨，同样多的钱能买到的东西变少，购买力随之下降。', '通货膨胀指大多数商品和服务的价格在一段时间里持续上涨。物价上涨后，同样一百元能买到的东西变少，购买力就下降。衡量通胀通常看消费者价格指数，它追踪一篮子商品和服务的价格。

通胀原因有需求拉动、成本推动和货币因素：需求旺盛而供给跟不上，价格会被推高；能源和工资成本上升，也会传导到售价；货币供给增长过快，则可能带来普遍涨价。温和通胀通常无碍，恶性通胀则会扰乱储蓄、工资和合同。

通胀还影响借贷和储蓄。名义利率减去通胀率，大致就是实际利率；存款利率低于通胀率时，购买力就会缩水。理解通胀有助于读懂利率、工资和回报的含义。', 'economics', 'basic', '["通货膨胀","购买力","实际利率","物价指数"]'::jsonb, 'growth', 1, '经济与管理', 'uni-economics'),
  ('uni-cs-data-structures', '数据结构基础', '选择数据的组织与存储方式，使查找、插入、删除等操作更高效。', '数据结构研究数据如何组织、存储和访问。数组按下标连续存放，随机访问快，但中间插入删除要移动元素；链表用节点与指针相连，插入删除方便，却只能顺序查找，还需额外存指针并管理内存。

栈和队列限制操作位置：栈后进先出，常用于括号匹配与撤销；队列先进先出，常用于任务排队与广度优先搜索。哈希表用哈希函数把键映射到位置，平均查找接近常数时间，但要处理冲突与扩容。

树与图能表达层次和关系：二叉搜索树按大小分左右子树，平衡后查找高效；图由顶点与边构成，可用邻接表存储，再借助遍历或最短路算法分析网络。选择结构要看操作重点与规模。', 'tech', 'basic', '["数据结构","链表","哈希表","二叉树"]'::jsonb, 'binary', 1, '计算机科学', 'uni-cs'),
  ('uni-cs-computer-networks', '计算机网络基础', '用分层协议把数据从一台主机送到另一台主机，实现可靠通信与互联。', '计算机网络让不同主机交换数据。网络常按功能分层：物理层传比特，数据链路层负责相邻节点间的帧，网络层用 IP 地址寻址并选择路径，传输层提供端到端传输，应用层面向具体服务。

传输层有 TCP 与 UDP 两种主要协议：TCP 建立连接，用确认、重传和流量控制保证可靠，适合网页、文件与邮件；UDP 不保证到达，时延低、开销小，适合直播、语音和游戏。

实际传输要经过分组交换：数据被切成带地址的分组，由路由器逐跳转发，再在接收端按序重组。域名系统把易记的域名翻译成 IP 地址；拥塞、丢包与路由选择决定了网络的实际体验。', 'tech', 'basic', '["计算机网络","TCP/IP","网络分层","分组交换"]'::jsonb, 'earth', 1, '计算机科学', 'uni-cs'),
  ('uni-cs-operating-systems', '操作系统原理', '操作系统管理处理器、内存与外存，为程序提供进程、虚拟内存与文件等抽象。', '操作系统是硬件与应用程序之间的管理者，负责分配处理器、内存和输入输出设备。它把运行程序抽象为进程，为每个进程保存寄存器与内存状态，并按时间片轮转或优先级调度，使多任务并发推进。

虚拟内存让程序不必装下全部数据：页面按需调入内存，暂不使用的换出到磁盘；地址转换由页表完成，快表缓存常用映射。置换不当会频繁换页，使系统变慢甚至抖动。

文件系统把磁盘块组织成目录与文件，用索引记录数据位置，并以权限控制访问。进程间共享数据需要信号量、互斥锁等同步机制；死锁是若干进程互相等待资源而无法推进的状态，可用有序分配或检测避免。', 'tech', 'advanced', '["操作系统","进程调度","虚拟内存","文件系统"]'::jsonb, 'logic', 2, '计算机科学', 'uni-cs'),
  ('uni-cs-machine-learning', '机器学习入门', '从数据中学习规律并用于预测，关键是泛化能力与对过拟合的防范。', '机器学习让计算机从数据中找出规律，而非靠人逐条编写规则。监督学习用带标签样本学习输入与输出的对应，如邮件分类和房价预测；无监督学习没有标签，重在发现分组或低维结构。

学习时通常先把数据分为训练集与测试集：算法在训练集上拟合参数以减小误差，再在测试集上评估对新样本的表现，即泛化能力。若一味追求训练集高分，学到的可能是偶然噪声，即过拟合；反之过于简单则欠拟合。

常用手段有交叉验证、正则化、增加样本与特征选择。评估指标要结合任务：分类可看准确率、精确率与召回率，回归常用平均误差；正负样本不均衡时，单看准确率容易误判。', 'tech', 'advanced', '["机器学习","监督学习","过拟合","泛化"]'::jsonb, 'probability', 2, '计算机科学', 'uni-cs'),
  ('tech-algorithm-complexity', '算法复杂度', '输入越大，算法耗时如何增长？大 O 记号比较的是增长趋势。', '算法复杂度衡量：输入变大时，算法需要的时间和内存怎样增长。常用大 O 记号描述趋势，比如 O(n) 表示耗时与规模成正比，O(n²) 表示按平方增长。它忽略常数和低次项，只看长期趋势。

复杂度从快到慢：常数、对数、线性、线性对数、平方和指数。有序数组用二分查找，每次缩小一半，是对数时间；逐个检查是线性时间；高效的比较排序能达到 O(n log n)。

选算法要看数据规模和实际限制。n 很小时，差别可能被常数开销掩盖；n 很大时，差的算法会慢得难以接受。空间复杂度描述额外内存的增长，很多问题要权衡时间和空间。', 'tech', 'advanced', '["时间复杂度","增长趋势","二分查找","空间复杂度"]'::jsonb, 'binary', 2, '计算机科学', 'uni-cs'),
  ('uni-psychology-attention-perception', '注意与知觉', '注意筛选有限信息，知觉再把感觉输入组织成有意义的对象与场景。', '注意是心理活动对一定对象的指向与集中，资源有限，因此人只能同时处理少量信息。选择性注意让人在嘈杂环境中听清一个声音；分配性注意支持边走路边交谈，但任务难度增加时容易出错。

知觉是对感觉信息的选择、组织与解释。它既受刺激本身影响，也受经验、期望与情境影响：同样一段语音，在熟悉的上下文里更容易被听懂；模糊图形可被看成不同的对象。

知觉具有恒常性与整体性：物体远近变化时，大小与颜色仍被知觉为相对稳定；人也会把零散刺激组合成完整图形。错觉说明知觉并非被动复制现实，而是一种主动建构，可用以检验理论或改进界面设计。', 'learning', 'basic', '["注意","知觉","选择性注意","知觉恒常性"]'::jsonb, 'focus', 1, '心理学', 'uni-psychology'),
  ('uni-psychology-cognitive-development', '认知发展理论', '皮亚杰用图式、同化与顺应解释儿童认知结构如何在适应中逐步升级。', '皮亚杰认为，认知发展是儿童在与环境互动中不断建构的结果。图式是组织经验的认知结构：遇到新信息时，儿童用已有图式解释，叫同化；旧图式无法解释时，就调整或重组图式，叫顺应。

他按思维方式的质变划分阶段：感知运动阶段靠动作认识世界，前运算阶段逐渐会用符号但常以自我为中心，具体运算阶段能理解守恒并做逻辑推理，形式运算阶段则能进行假设演绎。

阶段论强调儿童是主动的学习者，影响了发现式教学。但后续研究指出，发展阶段并非整齐同步，任务表述与经验会影响表现，训练也能让儿童更早掌握某些概念；应把阶段看作大致倾向，而非硬性界限。', 'learning', 'basic', '["认知发展","皮亚杰","图式","同化与顺应"]'::jsonb, 'growth', 1, '心理学', 'uni-psychology'),
  ('uni-psychology-social-influence', '社会影响与从众', '个体在真实或想象的群体压力下，改变判断、态度与行为的社会心理过程。', '从众是个体在群体压力下改变判断或行为，以与多数人保持一致。阿希的线段实验发现，面对多数人一致的错误答案，不少人会跟着出错；从众有时为获得接纳，有时是相信多数人掌握更多信息。

社会影响并不总是被动的服从。米尔格拉姆的服从实验显示，普通人可能服从权威做出伤害他人的行为，责任分散与情境压力会削弱道德约束；规范性影响与信息性影响是解释从众的两种机制。

群体还会带来社会促进、社会惰化与群体极化：他人在场可能提高熟练任务的成绩，也可能因责任分散而降低努力。理解这些效应有助于设计团队规则、公开承诺与监督，减少盲从。', 'learning', 'basic', '["从众","社会影响","服从实验","群体压力"]'::jsonb, 'balance', 1, '心理学', 'uni-psychology'),
  ('uni-psychology-research-methods', '心理学研究方法', '用实验、相关与观察等方法收集证据，并以信度、效度和伦理审查约束结论。', '心理学研究先提出可检验的问题与假设，再把抽象概念转为可测量的操作定义。变量分为自变量、因变量与控制变量；实验通过随机分配、操纵自变量并控制混淆因素，支持因果推断。

相关研究考察两个变量的共变关系，但不能直接说明因果：可能存在第三变量，也可能是反向因果。观察法、个案法与问卷调查各有长处，也各有样本偏差与自我报告偏差；结论的适用范围取决于抽样代表性。

研究质量看信度与效度：信度指结果的可重复性，效度指是否测到了想测的东西。研究报告应交代样本、程序、结果与局限；涉及人和动物的研究还须经伦理审查，保障知情同意与隐私。', 'learning', 'advanced', '["研究方法","实验设计","信度","效度"]'::jsonb, 'logic', 2, '心理学', 'uni-psychology'),
  ('learning-cognitive-load', '认知负荷', '工作记忆容量有限，学习材料的设计要减少无关负担、聚焦核心。', '认知负荷理论研究学习时工作记忆的负担。工作记忆容量有限，通常只能记住几项内容；长期记忆却几乎无限，能把知识组织成组块。学习就是把新信息加工后存入长期记忆；负担过重，理解就会卡住。

认知负荷分三类：内容难度决定的内在负荷、呈现方式不当带来的外在负荷，以及构建知识的相关负荷。图文分开、注释混乱、无关装饰都会白白占用工作记忆；把图和说明放在一起对照，能减少查找。

它提醒我们，信息并非越多越好：专家轻松处理的内容，对新手可能是重负，这就是专长反转效应。设计课程和界面时，减少干扰、分步骤呈现，能让工作记忆用在刀刃上。', 'learning', 'advanced', '["认知负荷","工作记忆","组块","专长反转"]'::jsonb, 'focus', 2, '心理学', 'uni-psychology'),
  ('voc-it-pivot-table', '数据透视表', '用拖拽字段的方式快速汇总大量表格数据，是办公场景中常用的分析工具。', '数据透视表是电子表格中用于快速汇总大量数据的工具。它把原始数据按字段分成行、列、值和筛选四个区域，只需拖动字段就能重新排列，不必逐条手工计算。

使用前要先检查数据源：第一行是完整字段名，每列只放一种信息，中间不留空行，也不合并单元格。例如把销售明细的日期拖到行、产品拖到列、金额拖到值，几分钟就能得到各产品的月度汇总。

数据更新后，在透视表上右键选择刷新即可同步结果，新增的记录要落在数据源区域内。透视表适合分类汇总与对比分析，原始明细仍应保留，源数据一改，汇总结果就可能变化。', 'tech', 'basic', '["数据透视表","电子表格","数据汇总","办公软件"]'::jsonb, 'binary', 1, '信息技术', 'voc-it'),
  ('voc-it-wireless-network', '无线网络配置', '从登录管理页面到设置密码与加密方式，让无线网络稳定又安全。', '配置家用或小型办公无线网络，先要用网线把电脑接到路由器的局域网口，再在浏览器地址栏输入机身标签上的管理地址，用默认账号登录后修改管理员密码。

无线设置的重点有三项：修改默认的无线名称，设置足够长的连接密码，选择 WPA2 或 WPA3 加密方式。若路由器支持双频，可把 2.4 GHz 和 5 GHz 分开命名，前者穿墙好，后者速度快，按设备位置选用。

改完保存并重启，用手机或电脑重新连接测试。遇到连不上，先确认无线开关与密码，再看信号强度和路由器位置；关闭远程管理、开启访客网络也能减少风险。', 'tech', 'basic', '["无线网络","路由器设置","无线加密","网络排障"]'::jsonb, 'wave', 1, '信息技术', 'voc-it'),
  ('voc-it-database-query', '数据库查询', '用查询语句从数据表中筛选、排序并关联出需要的信息，是数据岗位的基本功。', '数据库查询通常用结构化查询语言完成：用 SELECT 指定要取的列，用 FROM 指定数据表，用 WHERE 按条件筛选，用 ORDER BY 排序，用 GROUP BY 分组统计，比如查出某月金额最高的十笔订单。

实际工作很少只查一张表。订单表往往只存客户编号，要显示客户名称，就得用 JOIN 关联客户表。连接条件写错会产生大量重复行，要先弄清表之间的关系。

查询时只取需要的列、给筛选字段加索引、避免无意义的全表扫描，都能提升速度。修改数据前先用同样条件查询一遍确认范围，可防止误操作。', 'tech', 'advanced', '["数据库","查询语句","条件筛选","多表关联"]'::jsonb, 'binary', 2, '信息技术', 'voc-it'),
  ('voc-it-program-flow', '程序流程设计', '用流程图梳理顺序、分支和循环，把工作步骤变成计算机能执行的程序。', '写程序之前先画流程图，能避免想到哪写到哪。流程图用起止框表示开始和结束，用矩形表示处理步骤，用菱形表示判断，用箭头连接流向。判断框一定要有“是”和“否”两条出口，否则逻辑不完整。

任何程序都可以由三种结构组合而成：顺序执行、根据条件选择分支、重复执行循环。例如统计成绩时，先逐个读取成绩，再用条件判断是否及格，最后累加并输出结果，这就是顺序、分支和循环的配合。

画图时先用自然语言写清每一步，再对照流程图检查每条路径是否都有出口、循环条件能否结束。流程清楚后再选编程语言实现，调试时会省很多时间。', 'tech', 'advanced', '["流程图","程序结构","条件分支","循环控制"]'::jsonb, 'logic', 2, '信息技术', 'voc-it'),
  ('tech-binary', '二进制', '只用零和一计数，每一位代表二的幂，这就是计算机的语言。', '二进制是只用零和一计数的进位制，逢二进一，每一位代表二的幂。例如 1011 各位分别代表 8、4、2、1，加起来是十进制的 11。每一位叫一个比特，即 bit。

计算机偏爱二进制，是因为电路容易区分两种稳定状态，比如通电与断电。用两种状态表示零和一，抗干扰强，电路也更简单可靠。若用十进制，得区分十种电压，成本和出错率都高得多。

二进制不只用来表示数字。按约定编码，文字、图片和声音都能变成比特：字符集把文字映射为数字，图片把颜色编码为数值，声音则采样量化。理解二进制，就理解了数字设备如何把信息还原为是非状态。', 'tech', 'basic', '["二进制","比特","编码","进位制"]'::jsonb, 'binary', 1, '信息技术', 'voc-it'),
  ('voc-electrical-safety', '安全用电与触电急救', '认识触电的危险，掌握接地、漏电保护与触电急救，养成安全用电习惯。', '触电是电流通过人体造成的伤害，电流越大、通电时间越长，后果越严重。人体电阻有限，潮湿环境、赤脚或皮肤破损时更危险。检修设备前必须先断电、验电，并挂警示牌，不要用湿手操作开关。

保护措施主要有保护接地、保护接零和漏电保护器。金属外壳的电器要可靠接地，一旦内部绝缘损坏，电流经接地线流入大地，保护装置就能及时切断电源。漏电保护器需要定期按试验按钮检查，动作不灵要及时更换。

发现有人触电，先切断电源或用绝缘物挑开电线，再检查呼吸和心跳，必要时立即进行心肺复苏并拨打急救电话，绝不能直接用手去拉。', 'physics', 'basic', '["安全用电","触电防护","保护接地","漏电保护"]'::jsonb, 'force', 1, '电子电气', 'voc-electrical'),
  ('voc-electrical-multimeter', '万用表使用', '用万用表测量电压、电流和电阻，关键是选对档位并正确连接表笔。', '万用表是维修电工最常用的仪表，可以测直流电压、交流电压、电阻、通断和电流。测量前先看清被测量的种类和大致范围，把旋钮拨到对应档位；不清楚数值时，先选较大的量程，再逐步调小。

测电压时表笔并联在电路两端，测电流时要把表笔串入回路并换到专用插孔，测电阻和通断前必须断电。数字表显示超量程或只有一个“1”时，通常说明档位太小或线路断开，应停止测量重新检查。

用手接触表笔时不要碰到金属部分，测量高压或电容要按规程放电。用后拨回电压档或关机，长期不用取出电池，避免漏液损坏仪表。', 'physics', 'basic', '["万用表","电压测量","电阻测量","仪表使用"]'::jsonb, 'wave', 1, '电子电气', 'voc-electrical'),
  ('voc-electrical-motor-control', '电动机正反转控制', '了解三相异步电动机的转动原理，掌握接触器控制正反转的实用方法。', '三相异步电动机结构简单、维护方便，是工厂最常用的动力设备。定子绕组通入三相交流电后产生旋转磁场，转子在磁场中感应出电流，两者相互作用形成转矩，带动转轴旋转。改变任意两相电源线的接法，就能让电动机反转。

实际控制中常用两个交流接触器切换相序，并在控制回路中串入常闭触点做互锁，防止正转和反转同时接通造成短路。接触器线圈电压要与控制电源一致，热继电器则用于过载保护。

运行中要注意异响、过热和三相电流是否平衡。检修前必须切断电源并验电，防止误启动；电机长期不用或受潮后，应先检查绝缘再通电。', 'physics', 'advanced', '["三相异步电动机","正反转控制","接触器互锁","热继电器"]'::jsonb, 'force', 2, '电子电气', 'voc-electrical'),
  ('voc-electrical-sensors', '传感器应用', '让设备感知温度、位置和光线，传感器是自动化控制中不可缺少的“感官”。', '传感器把温度、压力、位置、光照等物理量转换成电信号，控制器据此做出判断。工厂常见的有接近开关、光电开关、温度传感器和压力变送器，分别用于检测金属物体靠近、产品是否到位以及温度和压力的变化。

接线时先看铭牌和说明书，确认供电电压与输出类型。多数接近开关和光电开关是两线或三线制，输出有常开和常闭之分，还要分清 NPN 与 PNP，才能与控制器输入端子正确连接。

安装位置会影响检测效果：光电开关要避开强光和粉尘，接近开关要留出足够的检测距离，并注意别让相邻传感器互相干扰。调试时先用指示灯观察动作，再接入程序验证。', 'physics', 'advanced', '["传感器","接近开关","光电开关","自动化检测"]'::jsonb, 'wave', 2, '电子电气', 'voc-electrical'),
  ('voc-mechanical-three-view', '三视图识读', '从主视图、俯视图和左视图读懂零件的形状，是按图加工的第一步。', '机械图样常用三视图表达零件形状：主视图从正面看，俯视图从上面看，左视图从左侧看。三个视图的摆放有固定位置，俯视图在主视图正下方，左视图在主视图正右方。

识图时抓住“长对正、高平齐、宽相等”的规律：主视图和俯视图长度对应，主视图和左视图高度对应，俯视图和左视图宽度对应。遇到看不见的内部结构，图中会用虚线表示，对称中心用点画线，尺寸数字默认以毫米为单位。

读图时先看整体轮廓和视图数量，再按封闭线框把零件拆成几部分，最后结合尺寸想象立体形状。拿不准的地方，可以用橡皮泥或纸盒捏出实物帮助验证。', 'physics', 'basic', '["三视图","机械制图","图样识读","投影规律"]'::jsonb, 'triangle', 1, '机械制造', 'voc-mechanical'),
  ('voc-mechanical-metals', '常用金属材料', '认识碳钢、合金钢、铸铁和有色金属的特点，按零件用途选对材料。', '机械零件最常用的材料是钢铁。碳钢按含碳量分为低碳钢、中碳钢和高碳钢：低碳钢塑性好、易焊接，中碳钢强度较高，常用来做轴和齿轮，高碳钢硬度高，适合制作刀具和量具。加入铬、镍等元素形成的合金钢，耐磨、耐腐蚀或耐高温性能更好。

铸铁含碳量高、脆性大，但减振和铸造性能好，常用于机床床身和箱体。铝、铜等有色金属密度小或导电导热好，适合做轻质零件、电线和轴承衬套。

选材要看零件的受力、加工方式和成本，不能只追求强度高。图纸上标注的材料牌号，是采购和热处理的重要依据，代用材料前要确认性能是否满足要求。', 'physics', 'basic', '["金属材料","钢铁材料","材料选用","机械制造"]'::jsonb, 'atom', 1, '机械制造', 'voc-mechanical'),
  ('voc-mechanical-tolerance', '公差配合与检测', '零件不可能做到绝对精确，公差规定允许的误差，配合决定孔与轴松紧。', '加工尺寸总会和设计值有偏差，所以图纸要给出公差。基本尺寸相同、相互结合的孔和轴，公差带之间的关系称为配合。孔的公差带在轴之上时是间隙配合，能相对转动；在轴之下时是过盈配合，靠压入或热装固定；两者交叠的是过渡配合。

例如轴径标注为直径五十、上偏差零点零二、下偏差负零点零一，合格尺寸就是四十九点九九到五十点零二毫米。加工后要用卡尺或千分尺测量，并与公差带比较，不能只看名义尺寸。

配合的选择影响装配和寿命：轴承位通常要求较紧的配合，滑动部位要留出间隙。测量时还要考虑量具误差和温度影响，避免把合格件误判为废品。', 'physics', 'advanced', '["尺寸公差","配合类型","千分尺","加工检验"]'::jsonb, 'balance', 2, '机械制造', 'voc-mechanical'),
  ('voc-mechanical-turning', '车削加工基础', '在车床上让工件旋转、刀具移动，把棒料加工成轴、套等回转体零件。', '车削是机械加工中最基本的切削方式。车床上工件随主轴旋转，车刀作直线进给，可以车外圆、端面、内孔、螺纹和锥面。加工轴类零件时，通常先把棒料夹紧在卡盘上，伸出长度不宜过长，必要时用尾座顶尖支撑。

切削用量包括切削速度、进给量和背吃刀量。粗车追求效率，可适当加大背吃刀量；精车追求表面质量，应提高转速、减小进给。操作时先对刀，再试切一小段，测量尺寸后调整刀补，确认无误再继续加工。

安全操作不能省：必须戴好防护眼镜、扎紧袖口，严禁戴手套操作旋转机床，铁屑要用钩子或刷子清除。下班前清扫机床、给导轨加注润滑油。', 'physics', 'advanced', '["车削","普通车床","切削用量","轴类零件"]'::jsonb, 'force', 2, '机械制造', 'voc-mechanical'),
  ('voc-business-bookkeeping', '借贷记账实务', '以“有借必有贷、借贷必相等”为规则，记录每一笔经济业务的方法。', '借贷记账法是会计常用的复式记账方法。它以“资产等于负债加所有者权益”为依据，把每个账户分为借方和贷方，规定资产、成本和费用类增加记借方，负债、所有者权益和收入类增加记贷方，减少则相反。

每笔业务至少涉及两个账户，借方的合计金额必须等于贷方的合计金额。例如用银行存款购买办公用品，借记管理费用，贷记银行存款。写分录时要先判断涉及哪些账户、各属于哪一类，再确定借贷方向和金额。

记账凭证后面要附原始单据，日期、摘要和金额应填写齐全。月末可编制试算平衡表，检查借贷总额是否相等；若不平衡，说明记账或计算有误，需要逐笔核对。', 'economics', 'basic', '["借贷记账法","复式记账","会计分录","会计基础"]'::jsonb, 'balance', 1, '财经商贸', 'voc-business'),
  ('voc-business-marketing-mix', '营销组合策略', '把产品、价格、渠道和促销搭配起来，形成一套完整的市场推广方案。', '营销组合通常指产品、价格、渠道和促销四个要素，英文中常称为 4P。产品要看能否解决顾客的问题；价格要考虑成本、顾客接受度和竞争对手；渠道决定顾客在哪里买到；促销则通过广告、活动、人员推销等方式传递信息。

四个要素需要相互配合。比如主打性价比的家用电器，定价贴近大众，渠道铺到商超和电商平台，促销强调实用和售后，整体就比只打广告更有效。若定位高端，包装、门店体验和服务也要跟上。

制定方案前先确定目标顾客，再逐项安排预算和负责人。活动结束后要比较销售额、客流和投入成本，判断哪些做法值得继续，而不是只看热闹场面。', 'economics', 'basic', '["营销组合","产品策略","定价策略","渠道推广"]'::jsonb, 'growth', 1, '财经商贸', 'voc-business'),
  ('voc-business-complaint', '客户投诉处理', '先安抚情绪、再弄清事实，按流程给出解决方案并跟踪回访，把投诉变信任。', '客户投诉时往往带着情绪，接待人员第一反应不是争辩，而是先听完并复述问题，表示理解。接待时要记录时间、订单号、问题经过和客户诉求，避免当场承诺自己权限之外的赔偿。

处理投诉通常分几步：先安抚情绪，再核实事实，能当场解决的立即办理；需要上报的，说明处理时限并留下联系方式。给出方案时尽量提供两种选择，比如退换货、补发或补偿券，让客户有台阶可下。

问题解决后做一次回访，确认客户是否满意。若同类投诉反复出现，要把原因反馈给产品或运营环节去改进，而不是只把这一次平息。', 'economics', 'basic', '["客户投诉","投诉处理","客户服务","沟通技巧"]'::jsonb, 'logic', 1, '财经商贸', 'voc-business'),
  ('voc-business-costing', '产品成本核算', '把材料、人工和制造费用归集到产品上，算出每件产品的真实成本。', '产品成本一般由直接材料、直接人工和制造费用三部分构成。直接材料和生产工人工资可以直接计入某批产品；车间水电、设备折旧和车间管理人员工资等制造费用，则需要按工时、机器工时或产量分摊到各产品。

核算时要先确定成本对象和核算期间，再归集费用。以按生产工时分配为例：制造费用总额除以总工时，得到每工时费用，再乘以各产品耗用工时，就是它应负担的制造费用。

单位成本等于总成本除以合格品数量。返工品、废品和期末在产品都会影响成本，不能简单忽略。算清成本才能合理定价、判断哪种产品更赚钱，也为降本提供依据。', 'economics', 'advanced', '["成本核算","产品成本","制造费用","成本管理"]'::jsonb, 'supply', 2, '财经商贸', 'voc-business'),
  ('voc-health-vitals', '生命体征测量', '测量体温、脉搏、呼吸和血压，是护理工作中判断身体状况最基本的操作。', '生命体征包括体温、脉搏、呼吸和血压。测量体温常用腋下法，先擦干腋窝，把体温计水银端放好，夹紧上臂约五到十分钟；用电子体温计时按说明书等待读数。测脉搏用食指、中指和无名指的指腹按桡动脉，数一分钟，注意节律和强弱。

呼吸可在测完脉搏后观察胸腹起伏，数满一分钟。测血压时让被测量者静坐休息，袖带与心脏同高，松紧以能插入一指为宜，连续测量两次取平均值，并记录左右手臂的差异。

测量前避免剧烈运动、饮酒和情绪激动，使用前后检查器械是否完好。数值明显偏离正常范围或伴有不适时，应复测并报告医护人员，不能只凭一次读数下结论。', 'biology', 'basic', '["生命体征","体温测量","脉搏测量","血压测量"]'::jsonb, 'wave', 1, '健康护理', 'voc-health'),
  ('voc-health-hand-hygiene', '七步洗手法', '用流动水和洗手液按七个步骤揉搓，能清除手部大部分微生物，预防交叉感染。', '洗手是预防交叉感染最简便有效的措施。按七步洗手法，先用流动水打湿双手，取适量洗手液，再依次揉搓掌心、手背、指缝、指背、拇指、指尖和手腕，每步至少来回五次。

整个揉搓过程不少于十五秒，注意指尖、拇指和指缝这些容易遗漏的部位。揉搓后用流动水冲净，用一次性纸巾或干净毛巾擦干，关水龙头时最好隔着纸巾，避免手再次被污染。

接触患者前后、接触体液或污染物后、饭前便后都要洗手。戴口罩、戴手套不能代替洗手，脱手套后仍应清洁双手；手部有明显污染时，应先用流动水洗手，再考虑使用手消毒剂。', 'biology', 'basic', '["手卫生","七步洗手法","感染控制","洗手步骤"]'::jsonb, 'water', 1, '健康护理', 'voc-health'),
  ('voc-health-cpr', '心肺复苏操作', '发现有人心跳呼吸骤停时，及时进行胸外按压和人工呼吸，为抢救争取时间。', '发现有人突然倒地、没有反应且没有正常呼吸，应立即呼救，请旁人拨打急救电话并取来自动体外除颤器。确认环境安全后，让患者仰卧在坚硬平面上，解开衣领，开始胸外按压。

按压位置在胸骨下半部，两乳头连线中点。双手掌根重叠，十指相扣，手臂伸直，垂直下压，深度约五到六厘米，频率每分钟一百到一百二十次，按压后让胸廓充分回弹。每按压三十次，做两次人工呼吸，吹气时捏住鼻子并观察胸廓是否隆起。

若接受过培训，应坚持到患者恢复反应或急救人员接手；不会人工呼吸时，可只做持续胸外按压。除颤器到达后尽早使用，按语音提示操作。', 'biology', 'advanced', '["心肺复苏","胸外按压","人工呼吸","急救"]'::jsonb, 'force', 2, '健康护理', 'voc-health'),
  ('voc-health-fall-prevention', '老年人防跌倒', '从环境改造、起身习惯和平衡锻炼入手，减少老年人跌倒的风险。', '跌倒是老年人受伤和住院的常见原因。多数跌倒发生在起床、如厕、洗澡和上下楼梯时，常与地面湿滑、门槛和台阶、光线不足、拖鞋不跟脚以及服用降压药、镇静药后头晕有关。

居家改造要抓几个重点：浴室铺防滑垫并安装扶手，床边和走廊装夜灯，清走地上的电线和杂物，常用物品放在伸手可及处。老人起身应遵循“起床三步”：先躺半分钟，再坐半分钟，然后扶稳站立半分钟，不着急走动。

平时可以练单脚站立、坐立起身等平衡和腿部力量动作，有需要时使用拐杖或助行器。一旦跌倒不要急着爬起，先判断有无剧痛或活动受限，怀疑骨折时保持原位并呼救。', 'biology', 'basic', '["老年照护","跌倒预防","居家安全","平衡训练"]'::jsonb, 'balance', 1, '健康护理', 'voc-health'),
  ('voc-tourism-check-in', '前台入住登记', '核对证件、确认预订、收取押金并发放房卡，是酒店前台接待的核心流程。', '客人到店时，前台先微笑问候并询问是否有预订。有预订的按姓名或确认号查找订单，核对房型、房价、入住和离店日期以及特殊要求；没有预订的则先查询房态，再介绍可售房型和价格。

办理登记时请客人出示有效身份证件，人证核对一致后，按规定录入住宿信息。说明押金金额、退房时间和早餐等权益，请客人签字确认，再制作房卡并介绍电梯和房间位置。

递房卡时用双手并告知客人房号，同时提醒保管好随身物品。若遇到证件不符或房间与预订不一致，应耐心沟通并请示主管，先解决客人的燃眉之急，再按流程补录或调整。', 'earth', 'basic', '["酒店前台","入住登记","证件核对","客房分配"]'::jsonb, 'logic', 1, '旅游服务', 'voc-tourism'),
  ('voc-tourism-guiding', '导游景点讲解', '用清晰有趣的讲解把风景和人文背景讲给游客，让行程更有收获。', '景点讲解不是背诵导游词。到达景点前，先介绍名称、位置和参观路线，提醒集合时间和注意事项；在景点里，再按游览顺序，把眼前看到的景物与历史故事、建筑特点或风土人情联系起来。

讲解时语速适中、声音清晰，多用提问和互动吸引游客。讲传说要说明这是民间故事，讲年代和数字要准确，不确定的内容宁可不说。遇到游客提问，知道就答，不知道就记下后核实。

还要留意团队状态：人多时把讲解词压缩，选择几个重点讲清楚；游客拍照或休息时适当留白。结束时做简短总结，并提醒带走垃圾、注意安全。', 'earth', 'basic', '["导游业务","景点讲解","导游词","游客沟通"]'::jsonb, 'earth', 1, '旅游服务', 'voc-tourism'),
  ('voc-tourism-housekeeping', '客房清洁整理', '按顺序清扫房间、更换布草并补充客用品，让客人住得干净舒适。', '客房清扫前先敲门，报明身份，确认无人或征得同意后再进入；门口挂有“请勿打扰”时不要擅自进入。进房后开窗通风，收集垃圾，撤下需要更换的床单、被套和枕套，注意不要抖动布草。

铺床时把床垫拉平，床单四角包紧，被套中线对齐，枕头放在床头居中。接着擦拭桌面、床头、电视和电话，清洁卫生间并补充毛巾、洗漱用品和饮用水，最后检查灯具、空调和遥控器是否正常。

清扫顺序一般从里到外、从上到下。离开前再核对一遍物品和客人遗留物，关好门窗、拉上窗帘，把发现的问题报给主管，并记录完成时间。', 'earth', 'basic', '["客房服务","客房清洁","铺床整理","卫生标准"]'::jsonb, 'water', 1, '旅游服务', 'voc-tourism'),
  ('voc-tourism-lost-guest', '游客走失处理', '团队游客走失时，先稳定其余游客并按预案寻找、上报和联系家属。', '团队旅游中游客走失，往往发生在人多的景区、自由活动或集合时间。发现游客未到时，导游应先确认集合人数和最后见到的地点，安抚其余游客、指定临时看护人，再安排寻找，避免整个团队跟着慌乱。

寻找时沿游览路线返回，联系景区广播和工作人员，请他们协助查找，并及时向旅行社报告。若超过约定时间仍无消息，应拨打报警电话，提供游客的姓名、体貌、衣着和最后出现位置。

找到后先确认身体状况和情绪，再决定是否继续行程，不要当众责备。事后记录经过并联系家属说明情况，检查集合和清点人数是否到位，必要时增加点名和联络，降低再次走失的可能。', 'earth', 'advanced', '["旅游安全","游客走失","应急处理","团队管理"]'::jsonb, 'focus', 2, '旅游服务', 'voc-tourism');

insert into public.content_meta (id, version, published_at, note) values (1, 3, '2027-01-01T00:00:00+08:00', '理阶 1.9.5 种子内容 v3：4 学段 / 28 星系 / 128 点卡；新增星座主题名 constellation_name（3D 星图星座）');
commit;

notify pgrst, 'reload schema';

select
  (select count(*) from public.seed_stages) as stages,
  (select count(*) from public.seed_clusters) as clusters,
  (select count(*) from public.seed_points) as points,
  (select count(*) from public.seed_cards) as cards,
  (select version from public.content_meta where id = 1) as version;
