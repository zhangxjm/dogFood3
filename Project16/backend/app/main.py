from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles
from contextlib import asynccontextmanager

from .config import settings
from .database import init_db, SessionLocal
from .models import User, Dynasty, Category, Author, Poetry
from .utils import get_password_hash
from .routers import (
    auth_router, users_router, poetries_router,
    submissions_router, reviews_router, interactions_router, admin_router
)


def init_admin_user():
    """初始化管理员用户"""
    db = SessionLocal()
    try:
        # 检查管理员是否已存在
        admin = db.query(User).filter(User.username == settings.ADMIN_USERNAME).first()
        if not admin:
            # 创建管理员用户
            admin = User(
                username=settings.ADMIN_USERNAME,
                email=settings.ADMIN_EMAIL,
                hashed_password=get_password_hash(settings.ADMIN_PASSWORD),
                nickname="系统管理员",
                role="admin",
                is_active=True
            )
            db.add(admin)
            db.commit()
            print("管理员用户已创建")
        else:
            print("管理员用户已存在")
    finally:
        db.close()


def init_sample_data():
    """初始化示例数据"""
    db = SessionLocal()
    try:
        # 检查是否已有数据
        dynasty_count = db.query(Dynasty).count()
        if dynasty_count > 0:
            print("示例数据已存在，跳过初始化")
            return
        
        # 初始化朝代
        dynasties = [
            Dynasty(name="唐", start_year=618, end_year=907, sort_order=1, description="唐朝是中国历史上最强盛的朝代之一，诗歌文化达到顶峰。"),
            Dynasty(name="宋", start_year=960, end_year=1279, sort_order=2, description="宋朝以词闻名，出现了许多著名词人。"),
            Dynasty(name="元", start_year=1271, end_year=1368, sort_order=3, description="元朝以曲著称，元曲是中国文学史上的重要组成部分。"),
            Dynasty(name="明", start_year=1368, end_year=1644, sort_order=4, description="明朝诗文都有一定成就，出现了众多文学流派。"),
            Dynasty(name="清", start_year=1636, end_year=1912, sort_order=5, description="清朝诗词创作丰富，出现了许多著名诗人。"),
        ]
        for d in dynasties:
            db.add(d)
        db.commit()
        
        # 初始化分类
        categories = [
            Category(name="抒情", sort_order=1, description="抒发个人情感的诗词"),
            Category(name="写景", sort_order=2, description="描绘自然景色的诗词"),
            Category(name="怀古", sort_order=3, description="咏史怀古的诗词"),
            Category(name="送别", sort_order=4, description="送别友人的诗词"),
            Category(name="思乡", sort_order=5, description="思念家乡的诗词"),
            Category(name="爱情", sort_order=6, description="描写爱情的诗词"),
        ]
        for c in categories:
            db.add(c)
        db.commit()
        
        # 获取朝代和分类
        tang_dynasty = db.query(Dynasty).filter(Dynasty.name == "唐").first()
        song_dynasty = db.query(Dynasty).filter(Dynasty.name == "宋").first()
        lyric_category = db.query(Category).filter(Category.name == "抒情").first()
        scenery_category = db.query(Category).filter(Category.name == "写景").first()
        
        # 初始化作者
        authors = [
            Author(name="李白", dynasty_id=tang_dynasty.id if tang_dynasty else None, birth_year=701, death_year=762, biography="李白，字太白，号青莲居士，唐代伟大的浪漫主义诗人。"),
            Author(name="杜甫", dynasty_id=tang_dynasty.id if tang_dynasty else None, birth_year=712, death_year=770, biography="杜甫，字子美，唐代伟大的现实主义诗人。"),
            Author(name="苏轼", dynasty_id=song_dynasty.id if song_dynasty else None, birth_year=1037, death_year=1101, biography="苏轼，字子瞻，号东坡居士，宋代文学家。"),
            Author(name="李清照", dynasty_id=song_dynasty.id if song_dynasty else None, birth_year=1084, death_year=1155, biography="李清照，号易安居士，宋代著名女词人。"),
        ]
        for a in authors:
            db.add(a)
        db.commit()
        
        # 获取作者
        libai = db.query(Author).filter(Author.name == "李白").first()
        dufu = db.query(Author).filter(Author.name == "杜甫").first()
        sushi = db.query(Author).filter(Author.name == "苏轼").first()
        
        # 初始化示例诗词
        poetries = [
            Poetry(
                title="静夜思",
                content="床前明月光，疑是地上霜。\n举头望明月，低头思故乡。",
                author_id=libai.id if libai else None,
                dynasty_id=tang_dynasty.id if tang_dynasty else None,
                category_id=scenery_category.id if scenery_category else None,
                poetry_type="诗",
                annotation="这是一首思乡诗，写的是在寂静的月夜思念家乡的感受。",
                appreciation="这首诗写的是在寂静的月夜思念家乡的感受。诗的前两句，是写诗人在作客他乡的特定环境中一刹那间所产生的错觉。",
                translation="明亮的月光洒在床前的窗户纸上，好像地上泛起了一层白霜。\n我禁不住抬起头来，看那天窗外空中的一轮明月，不由得低头沉思，想起远方的家乡。"
            ),
            Poetry(
                title="春望",
                content="国破山河在，城春草木深。\n感时花溅泪，恨别鸟惊心。\n烽火连三月，家书抵万金。\n白头搔更短，浑欲不胜簪。",
                author_id=dufu.id if dufu else None,
                dynasty_id=tang_dynasty.id if tang_dynasty else None,
                category_id=lyric_category.id if lyric_category else None,
                poetry_type="诗",
                annotation="这是一首五言律诗，作于唐肃宗至德二年（757）。",
                appreciation="这首诗的前四句写春日长安凄惨破败的景象，饱含着兴衰感慨；后四句写诗人挂念亲人、心系国事的情怀，充溢着凄苦哀思。"
            ),
            Poetry(
                title="水调歌头·明月几时有",
                content="明月几时有？把酒问青天。不知天上宫阙，今夕是何年。\n我欲乘风归去，又恐琼楼玉宇，高处不胜寒。\n起舞弄清影，何似在人间？\n\n转朱阁，低绮户，照无眠。\n不应有恨，何事长向别时圆？\n人有悲欢离合，月有阴晴圆缺，此事古难全。\n但愿人长久，千里共婵娟。",
                author_id=sushi.id if sushi else None,
                dynasty_id=song_dynasty.id if song_dynasty else None,
                category_id=lyric_category.id if lyric_category else None,
                poetry_type="词",
                metrical_pattern="水调歌头",
                annotation="这首词是苏轼在密州时作的，是中秋望月怀人之作。",
                appreciation="此词是中秋望月怀人之作，表达了对胞弟苏辙的无限怀念。词人运用形象描绘手法，勾勒出一种皓月当空、亲人千里、孤高旷远的境界氛围。"
            ),
        ]
        for p in poetries:
            db.add(p)
        db.commit()
        
        print("示例数据已初始化")
    except Exception as e:
        print(f"初始化示例数据失败: {e}")
        db.rollback()
    finally:
        db.close()


@asynccontextmanager
async def lifespan(app: FastAPI):
    """应用生命周期管理"""
    # 启动时初始化
    print("正在初始化数据库...")
    init_db()
    
    print("正在初始化管理员用户...")
    init_admin_user()
    
    print("正在初始化示例数据...")
    init_sample_data()
    
    print("应用启动完成！")
    yield
    # 关闭时清理（如果需要）
    print("应用正在关闭...")


# 创建 FastAPI 应用
app = FastAPI(
    title=settings.APP_NAME,
    version=settings.APP_VERSION,
    description="一个全栈在线诗词赏析投稿平台",
    lifespan=lifespan
)

# 配置 CORS
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.CORS_ORIGINS,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 注册路由
app.include_router(auth_router, prefix=settings.API_PREFIX)
app.include_router(users_router, prefix=settings.API_PREFIX)
app.include_router(poetries_router, prefix=settings.API_PREFIX)
app.include_router(submissions_router, prefix=settings.API_PREFIX)
app.include_router(reviews_router, prefix=settings.API_PREFIX)
app.include_router(interactions_router, prefix=settings.API_PREFIX)
app.include_router(admin_router, prefix=settings.API_PREFIX)


@app.get("/")
async def root():
    """根路径"""
    return {
        "name": settings.APP_NAME,
        "version": settings.APP_VERSION,
        "docs": "/docs",
        "api_prefix": settings.API_PREFIX
    }


@app.get("/health")
async def health_check():
    """健康检查"""
    return {"status": "healthy"}
