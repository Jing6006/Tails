const fs = require("fs");
const path = require("path");
const PptxGenJS = require(
  "C:/Users/李璟/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/pptxgenjs"
);

const pptx = new PptxGenJS();
pptx.layout = "LAYOUT_WIDE";
pptx.author = "Codex";
pptx.company = "Tails";
pptx.subject = "Tails 学员管理系统毕业答辩";
pptx.title = "Tails 学员管理系统毕业答辩";
pptx.lang = "zh-CN";
pptx.theme = {
  headFontFace: "Microsoft YaHei",
  bodyFontFace: "Microsoft YaHei",
  lang: "zh-CN",
};

const OUT = path.join(__dirname, "Tails_毕设答辩PPT_自动生成版.pptx");

const C = {
  navy: "14324A",
  teal: "1B6B73",
  mint: "DCEEEB",
  cream: "F6F1E8",
  sand: "E7DDCF",
  coral: "D86C52",
  gold: "D7A84A",
  ink: "1D2430",
  text: "334155",
  white: "FFFFFF",
  line: "C9D5DB",
  pale: "F8FBFC",
};

function addPageNum(slide, n) {
  slide.addText(String(n).padStart(2, "0"), {
    x: 12.45,
    y: 7.02,
    w: 0.45,
    h: 0.2,
    align: "right",
    fontFace: "Calibri",
    fontSize: 10,
    color: C.navy,
    margin: 0,
  });
}

function addFooter(slide, text = "Tails 学员管理系统 | 毕业设计答辩") {
  slide.addText(text, {
    x: 0.55,
    y: 7.0,
    w: 4.5,
    h: 0.18,
    fontSize: 9,
    color: "6B7280",
    margin: 0,
  });
}

function addTitleBand(slide, title, tag) {
  slide.addShape(pptx.ShapeType.rect, {
    x: 0,
    y: 0,
    w: 13.333,
    h: 0.95,
    line: { color: C.navy, transparency: 100 },
    fill: { color: C.navy },
  });
  slide.addText(title, {
    x: 0.55,
    y: 0.2,
    w: 8.2,
    h: 0.38,
    fontSize: 25,
    bold: true,
    color: C.white,
    margin: 0,
  });
  if (tag) {
    slide.addShape(pptx.ShapeType.roundRect, {
      x: 10.75,
      y: 0.2,
      w: 1.85,
      h: 0.32,
      rectRadius: 0.06,
      line: { color: C.gold, transparency: 100 },
      fill: { color: C.gold },
    });
    slide.addText(tag, {
      x: 10.75,
      y: 0.235,
      w: 1.85,
      h: 0.2,
      fontSize: 10,
      bold: true,
      align: "center",
      color: C.ink,
      margin: 0,
    });
  }
}

function addBulletList(slide, items, opts = {}) {
  const runs = [];
  items.forEach((item, idx) => {
    runs.push({
      text: item,
      options: { bullet: true, breakLine: idx !== items.length - 1 },
    });
  });
  slide.addText(runs, {
    x: opts.x ?? 0.8,
    y: opts.y ?? 1.55,
    w: opts.w ?? 5.2,
    h: opts.h ?? 4.8,
    fontSize: opts.fontSize ?? 16,
    color: opts.color ?? C.text,
    breakLine: false,
    valign: "top",
    paraSpaceAfterPt: 10,
    margin: 0,
  });
}

function addCard(slide, x, y, w, h, title, body, accent = C.teal) {
  slide.addShape(pptx.ShapeType.roundRect, {
    x,
    y,
    w,
    h,
    rectRadius: 0.08,
    line: { color: accent, width: 1.2 },
    fill: { color: C.white },
    shadow: { type: "outer", color: "000000", blur: 1.5, offset: 1, angle: 45, opacity: 0.12 },
  });
  slide.addShape(pptx.ShapeType.rect, {
    x: x + 0.14,
    y: y + 0.18,
    w: 0.12,
    h: h - 0.36,
    line: { color: accent, transparency: 100 },
    fill: { color: accent },
  });
  slide.addText(title, {
    x: x + 0.38,
    y: y + 0.22,
    w: w - 0.55,
    h: 0.28,
    fontSize: 18,
    bold: true,
    color: C.ink,
    margin: 0,
  });
  slide.addText(body, {
    x: x + 0.38,
    y: y + 0.62,
    w: w - 0.55,
    h: h - 0.82,
    fontSize: 13.5,
    color: C.text,
    valign: "top",
    margin: 0,
  });
}

function addStat(slide, x, y, w, h, num, label, fill, textColor = C.white) {
  slide.addShape(pptx.ShapeType.roundRect, {
    x, y, w, h,
    rectRadius: 0.06,
    line: { color: fill, transparency: 100 },
    fill: { color: fill },
  });
  slide.addText(num, {
    x: x + 0.1,
    y: y + 0.18,
    w: w - 0.2,
    h: 0.45,
    fontSize: 28,
    bold: true,
    align: "center",
    color: textColor,
    margin: 0,
  });
  slide.addText(label, {
    x: x + 0.1,
    y: y + 0.72,
    w: w - 0.2,
    h: 0.22,
    fontSize: 11,
    align: "center",
    color: textColor,
    margin: 0,
  });
}

function addSectionPill(slide, text, x, y, color = C.teal) {
  slide.addShape(pptx.ShapeType.roundRect, {
    x, y, w: 1.65, h: 0.28,
    rectRadius: 0.06,
    line: { color, transparency: 100 },
    fill: { color },
  });
  slide.addText(text, {
    x, y: y + 0.04, w: 1.65, h: 0.16,
    fontSize: 10, bold: true, color: C.white, align: "center", margin: 0,
  });
}

function addTimelineStep(slide, x, y, idx, title, body, color) {
  slide.addShape(pptx.ShapeType.ellipse, {
    x, y, w: 0.42, h: 0.42,
    line: { color, transparency: 100 },
    fill: { color },
  });
  slide.addText(String(idx), {
    x, y: y + 0.08, w: 0.42, h: 0.18,
    fontSize: 14, bold: true, align: "center", color: C.white, margin: 0,
  });
  slide.addText(title, {
    x: x + 0.58, y: y - 0.01, w: 2.3, h: 0.22,
    fontSize: 15, bold: true, color: C.ink, margin: 0,
  });
  slide.addText(body, {
    x: x + 0.58, y: y + 0.24, w: 2.45, h: 0.6,
    fontSize: 11.5, color: C.text, margin: 0,
  });
}

function addNotes(slide, notes) {
  slide.addNotes(notes);
}

function slideCover() {
  const slide = pptx.addSlide();
  slide.background = { color: C.navy };

  slide.addShape(pptx.ShapeType.rect, {
    x: 0,
    y: 0,
    w: 13.333,
    h: 7.5,
    line: { color: C.navy, transparency: 100 },
    fill: { color: C.navy },
  });
  slide.addShape(pptx.ShapeType.rect, {
    x: 8.7,
    y: 0,
    w: 4.633,
    h: 7.5,
    line: { color: C.teal, transparency: 100 },
    fill: { color: C.teal, transparency: 12 },
  });
  slide.addShape(pptx.ShapeType.rect, {
    x: 8.3,
    y: 0.55,
    w: 4.2,
    h: 6.35,
    line: { color: C.gold, transparency: 100 },
    fill: { color: C.gold, transparency: 78 },
  });
  slide.addText("Tails", {
    x: 0.68,
    y: 0.9,
    w: 2.1,
    h: 0.4,
    fontSize: 18,
    bold: true,
    color: C.gold,
    charSpacing: 4,
    margin: 0,
  });
  slide.addText("学员管理系统", {
    x: 0.72,
    y: 1.8,
    w: 5.2,
    h: 0.7,
    fontSize: 31,
    bold: true,
    color: C.white,
    margin: 0,
  });
  slide.addText("毕业设计答辩汇报", {
    x: 0.72,
    y: 2.55,
    w: 4.8,
    h: 0.45,
    fontSize: 20,
    color: "DDE7EC",
    margin: 0,
  });
  slide.addText("面向培训机构场景的双端协同管理平台", {
    x: 0.72,
    y: 3.12,
    w: 5.55,
    h: 0.36,
    fontSize: 13.5,
    color: "C8D5DD",
    italic: true,
    margin: 0,
  });
  slide.addText("技术关键词", {
    x: 0.72,
    y: 4.1,
    w: 1.5,
    h: 0.2,
    fontSize: 11,
    bold: true,
    color: C.gold,
    margin: 0,
  });
  ["Spring Boot 3.4.7", "Vue 3 + Element Plus", "微信小程序", "MySQL + Redis + JWT"].forEach((item, i) => {
    slide.addShape(pptx.ShapeType.roundRect, {
      x: 0.72 + (i % 2) * 2.55,
      y: 4.45 + Math.floor(i / 2) * 0.52,
      w: 2.2,
      h: 0.34,
      rectRadius: 0.06,
      line: { color: "A8BCC7", width: 0.8 },
      fill: { color: C.white, transparency: 92 },
    });
    slide.addText(item, {
      x: 0.8 + (i % 2) * 2.55,
      y: 4.54 + Math.floor(i / 2) * 0.52,
      w: 2.0,
      h: 0.15,
      fontSize: 10.5,
      align: "center",
      color: C.white,
      margin: 0,
    });
  });
  slide.addText("答辩内容将围绕项目背景、系统设计、关键实现、创新点与改进方向展开。", {
    x: 0.72,
    y: 6.38,
    w: 5.65,
    h: 0.38,
    fontSize: 12.5,
    color: "D7E3E8",
    margin: 0,
  });
  addNotes(
    slide,
    "开场建议控制在40秒左右。先介绍题目和场景，再强调这是后台管理端与微信小程序学生端协同的系统，最后自然过渡到接下来的汇报结构。"
  );
}

function slideOverview() {
  const slide = pptx.addSlide();
  slide.background = { color: C.cream };
  addTitleBand(slide, "项目概述与研究背景", "OVERVIEW");

  addCard(
    slide,
    0.62,
    1.35,
    4.0,
    2.2,
    "项目定位",
    "Tails 是一个面向培训机构日常教学与管理场景的信息化系统，采用前后端分离架构，包含 Web 管理端、Spring Boot 后端以及微信小程序学生端。"
  );
  addCard(
    slide,
    4.77,
    1.35,
    4.0,
    2.2,
    "现实问题",
    "传统培训机构在学员信息、考勤请假、学习资源和学习进度管理上往往依赖表格、群聊或人工记录，导致数据分散、流程效率低、学习过程难追踪。"
  );
  addCard(
    slide,
    8.92,
    1.35,
    3.8,
    2.2,
    "建设目标",
    "实现核心业务线上化、构建双端协同闭环，并通过学习站进度追踪、数据导出、系统监控等能力提升项目完整度与展示效果。"
  );

  addSectionPill(slide, "三类价值", 0.7, 4.1, C.coral);
  addBulletList(slide, [
    "管理价值：统一维护学员、员工、班级、考勤、请假和论坛等基础业务数据。",
    "教学价值：通过学习站视频与学习进度统计，形成“资源发布到学习结果跟踪”的闭环。",
    "工程价值：体现前后端分离、多端联动、权限认证、缓存、导出和监控等综合开发能力。"
  ], { x: 0.72, y: 4.5, w: 6.1, h: 2.1, fontSize: 15 });

  addStat(slide, 8.35, 4.45, 1.25, 1.0, "2", "前端终端", C.navy);
  addStat(slide, 9.78, 4.45, 1.25, 1.0, "1", "统一后端", C.teal);
  addStat(slide, 11.2, 4.45, 1.25, 1.0, "10+", "核心模块", C.coral);
  addFooter(slide);
  addPageNum(slide, 2);
  addNotes(
    slide,
    "这一页重点讲为什么要做这个系统。建议按“项目面向谁、解决什么问题、最终带来什么价值”三个句式来讲，逻辑更清楚。"
  );
}

function slideArchitecture() {
  const slide = pptx.addSlide();
  slide.background = { color: C.white };
  addTitleBand(slide, "系统总体架构", "ARCH");

  addSectionPill(slide, "前端与后端分离", 0.72, 1.15, C.teal);
  addCard(slide, 0.78, 1.65, 3.55, 1.45, "Web 管理端", "基于 Vue 3 + Vite + Element Plus，主要服务于管理员与教师，用于数据维护、审核、统计和运营管理。", C.teal);
  addCard(slide, 0.78, 3.35, 3.55, 1.45, "微信小程序学生端", "基于微信小程序原生框架，覆盖学生日常高频场景，包括学习站、请假、论坛和个人中心。", C.coral);
  addCard(slide, 4.9, 2.45, 3.55, 1.45, "Spring Boot 后端", "统一提供 RESTful API，负责业务逻辑处理、数据访问、JWT 鉴权、Redis 会话辅助和多端业务编排。", C.navy);
  addCard(slide, 9.0, 1.65, 3.55, 1.1, "MySQL", "存储学员、班级、考勤、论坛、视频和学习进度等业务数据。", C.gold);
  addCard(slide, 9.0, 3.0, 3.55, 1.1, "Redis", "用于 token 管理、缓存和会话辅助，提升鉴权与访问效率。", C.teal);
  addCard(slide, 9.0, 4.35, 3.55, 1.1, "OSS / 监控 / 扩展能力", "支持视频与图片资源存储，并集成导出、监控、WebSocket 和 AI 扩展能力。", C.coral);

  slide.addShape(pptx.ShapeType.line, { x: 4.33, y: 2.35, w: 0.52, h: 0, line: { color: C.line, width: 2.2 } });
  slide.addShape(pptx.ShapeType.line, { x: 4.33, y: 4.05, w: 0.52, h: -0.78, line: { color: C.line, width: 2.2 } });
  slide.addShape(pptx.ShapeType.line, { x: 8.47, y: 3.18, w: 0.42, h: 0, line: { color: C.line, width: 2.2 } });
  slide.addShape(pptx.ShapeType.line, { x: 8.47, y: 3.18, w: 0.42, h: -1.0, line: { color: C.line, width: 2.2 } });
  slide.addShape(pptx.ShapeType.line, { x: 8.47, y: 3.18, w: 0.42, h: 1.0, line: { color: C.line, width: 2.2 } });

  slide.addText("统一接口 + Token 校验 + 数据协同", {
    x: 4.84,
    y: 5.95,
    w: 3.7,
    h: 0.28,
    fontSize: 12.5,
    bold: true,
    align: "center",
    color: C.navy,
    margin: 0,
  });
  addFooter(slide);
  addPageNum(slide, 3);
  addNotes(
    slide,
    "讲架构时不要只报技术名词，重点说明各端职责：管理端负责维护和统计，小程序端负责学生高频使用，后端负责统一业务服务。"
  );
}

function slideTechStack() {
  const slide = pptx.addSlide();
  slide.background = { color: C.pale };
  addTitleBand(slide, "技术选型与理由", "STACK");

  addCard(slide, 0.7, 1.45, 4.0, 4.9, "后端技术栈", [
    "Java 17 / Spring Boot 3.4.7",
    "MyBatis + MySQL + PageHelper",
    "Redis + JWT",
    "Swagger / SpringDoc",
    "Apache POI / OSHI / WebSocket",
  ].join("\n"), C.navy);

  addCard(slide, 4.88, 1.45, 4.0, 4.9, "管理端与学生端", [
    "Vue 3 + Vite + Element Plus",
    "Pinia + Vue Router + Axios",
    "ECharts 可视化",
    "微信小程序原生框架",
    "WXML / WXSS / JavaScript",
  ].join("\n"), C.teal);

  addCard(slide, 9.05, 1.45, 3.6, 4.9, "选型理由", [
    "Spring Boot 生态成熟，集成成本低，适合中小型管理系统快速开发。",
    "MyBatis 对复杂查询和统计 SQL 控制更灵活，更符合本项目多表查询需求。",
    "Vue 3 与 Element Plus 适合后台管理场景，小程序适合学生移动端高频使用。"
  ].join("\n"), C.coral);

  addFooter(slide, "答辩建议：重点回答“为什么这样选”，而不是只罗列技术名词");
  addPageNum(slide, 4);
  addNotes(
    slide,
    "如果老师追问技术选型，可以从三个角度回答：项目规模、开发周期、后续维护。这样会显得更有工程判断。"
  );
}

function slideModules() {
  const slide = pptx.addSlide();
  slide.background = { color: C.white };
  addTitleBand(slide, "功能模块设计", "MODULES");

  const blocks = [
    ["学员 / 员工 / 班级", "基础数据管理是其它模块的前提，支撑考勤、请假和学习统计。 ", C.navy],
    ["考勤与请假", "实现学生提交、后台处理、状态展示与教学管理流程衔接。", C.teal],
    ["论坛互动", "支持发帖、评论与互动，增强师生交流能力。", C.coral],
    ["学习站", "包括视频管理、学生播放、断点续播和进度同步。", C.gold],
    ["数据导出", "基于 Apache POI 输出业务数据，方便留档与分析。", C.teal],
    ["系统监控 / AI 扩展", "补足项目完整度，体现工程化与扩展潜力。", C.navy],
  ];

  blocks.forEach((item, i) => {
    const col = i % 3;
    const row = Math.floor(i / 3);
    addCard(slide, 0.72 + col * 4.15, 1.55 + row * 2.25, 3.72, 1.82, item[0], item[1], item[2]);
  });

  slide.addText("模块之间并不是孤立的。以学习站为例，视频资源由管理端维护，学生端播放后回传进度，再由后台完成统计分析，这体现了跨端协同的业务闭环。", {
    x: 0.9,
    y: 6.35,
    w: 11.55,
    h: 0.45,
    fontSize: 13,
    italic: true,
    color: C.text,
    margin: 0,
  });
  addFooter(slide);
  addPageNum(slide, 5);
  addNotes(
    slide,
    "这一页适合快速扫过，挑 2 到 3 个最能体现工作量的模块展开，比如请假流程、论坛互动和学习站闭环。"
  );
}

function slideStudyLoop() {
  const slide = pptx.addSlide();
  slide.background = { color: C.cream };
  addTitleBand(slide, "核心亮点：学习站进度闭环", "HIGHLIGHT");

  addSectionPill(slide, "闭环流程", 0.72, 1.18, C.coral);
  addTimelineStep(slide, 0.9, 2.0, 1, "后台维护视频", "管理员维护视频标题、封面、资源地址和状态。", C.navy);
  addTimelineStep(slide, 3.3, 2.0, 2, "学生端进入学习站", "小程序展示视频列表，学生选择内容进入播放页。", C.teal);
  addTimelineStep(slide, 5.72, 2.0, 3, "播放时记录进度", "播放过程中记录当前位置、进度比例，并进行断点续播。", C.coral);
  addTimelineStep(slide, 8.14, 2.0, 4, "后端持久化", "将数据写入 sys_video_study_progress 表，保存学员与视频维度的学习关系。", C.gold);
  addTimelineStep(slide, 10.56, 2.0, 5, "管理端统计展示", "查看学习人数、已开始人数、平均进度、完成情况与学员明细。", C.teal);

  addCard(slide, 0.78, 3.65, 4.15, 2.15, "为什么这是重点", "它不只是“上传视频给学生看”，而是把资源管理、播放行为、进度同步和统计分析贯通起来，体现系统从资源投放到学习结果追踪的完整过程。", C.coral);
  addCard(slide, 5.1, 3.65, 3.55, 2.15, "实现关注点", "小程序播放页、本地缓存工具、进度上报接口、管理端学习详情页，以及进度表设计都需要保持一致。", C.navy);
  addCard(slide, 8.85, 3.65, 3.7, 2.15, "答辩表达建议", "如果老师问难点，可以直接围绕“多端联动、数据一致性、进度同步频率控制”三个关键词回答。", C.teal);

  addFooter(slide);
  addPageNum(slide, 6);
  addNotes(
    slide,
    "这一页建议重点讲，因为它最能体现项目特色。你可以用“发布视频、学生学习、后端留痕、管理端统计”四步法来解释。"
  );
}

function slideDbApi() {
  const slide = pptx.addSlide();
  slide.background = { color: C.white };
  addTitleBand(slide, "数据库与接口设计", "DATA");

  addCard(slide, 0.72, 1.45, 4.05, 4.95, "数据库设计思路", [
    "根据业务实体建表：学员、员工、班级、考勤、请假、论坛帖子、评论、视频等。",
    "学习进度表 `sys_video_study_progress` 单独建表，用于保存“学员 + 视频”维度的学习记录。",
    "这样的设计既减少数据混杂，也方便后续统计和多表联查。"
  ].join("\n"), C.navy);

  addCard(slide, 4.92, 1.45, 4.0, 4.95, "接口设计思路", [
    "后端统一提供 RESTful API，管理端与小程序端复用同一套业务服务。",
    "接口返回风格保持统一，便于前端处理成功、失败和异常分支。",
    "新增接口时要兼顾 Web 管理端与小程序端字段兼容性。"
  ].join("\n"), C.teal);

  addCard(slide, 9.08, 1.45, 3.55, 4.95, "为什么不用简单 CRUD", [
    "请假模块不是简单保存数据，而是包含学生提交、后台处理与状态反馈。",
    "学习站模块不是单纯视频管理，而是带有学习行为记录与统计分析。",
    "因此系统是在 CRUD 基础上叠加了业务流程和跨端协同。"
  ].join("\n"), C.coral);

  addFooter(slide);
  addPageNum(slide, 7);
  addNotes(
    slide,
    "如果老师问数据库为什么这么设计，可以围绕“按实体拆分、按关系建表、为统计服务”三个层次来答。"
  );
}

function slideSecurity() {
  const slide = pptx.addSlide();
  slide.background = { color: C.pale };
  addTitleBand(slide, "认证、安全与稳定性", "SECURITY");

  addBulletList(slide, [
    "登录认证采用 JWT，前端登录后携带 Token 访问受保护接口，后端解析 Token 判断用户身份。",
    "Redis 用于 Token 管理和缓存辅助，提升会话处理效率。",
    "MyBatis 使用参数绑定方式，尽量避免直接拼接 SQL，降低 SQL 注入风险。",
    "前后端都进行参数校验，减少无效或异常数据进入系统。",
    "接口统一返回格式，便于前端处理异常并提升系统可维护性。"
  ], { x: 0.78, y: 1.55, w: 6.25, h: 4.9, fontSize: 15 });

  addCard(slide, 7.55, 1.55, 4.7, 1.6, "性能考虑", "列表接口使用分页，热点数据可借助 Redis 缓存；学习进度同步不会按秒频繁上报，而是在合适时机同步，降低服务端压力。", C.teal);
  addCard(slide, 7.55, 3.45, 4.7, 1.6, "稳定性考虑", "通过分层结构、异常处理、参数校验和核心流程测试来保证系统稳定运行。", C.navy);
  addCard(slide, 7.55, 5.35, 4.7, 1.0, "上线前仍需补强", "HTTPS、权限细化、日志审计、限流、备份和更完整的安全测试。", C.coral);

  addFooter(slide);
  addPageNum(slide, 8);
  addNotes(
    slide,
    "这页回答老师的常规追问最有用，比如安全性、性能、稳定性。记得强调“毕设已完成核心闭环，生产级仍需进一步增强”。"
  );
}

function slideDifficulties() {
  const slide = pptx.addSlide();
  slide.background = { color: C.white };
  addTitleBand(slide, "项目难点与解决思路", "DIFFICULTY");

  addCard(slide, 0.72, 1.52, 3.95, 4.95, "难点 1\n多端数据联动", "同一业务往往需要后端接口、数据库、Web 管理端和小程序端共同配合。例如学习进度模块既要保证播放记录上报，又要让后台统计结果准确展示。", C.navy);
  addCard(slide, 4.82, 1.52, 3.95, 4.95, "难点 2\n数据一致性", "接口字段、状态流转和业务含义必须在不同端保持一致，否则容易出现页面展示和数据库记录不匹配的问题。", C.teal);
  addCard(slide, 8.92, 1.52, 3.7, 4.95, "难点 3\n答辩表达", "很多功能看起来像常规管理系统，但真正的工作量在于联调和闭环。答辩时要把“流程串起来讲”，不要只按页面介绍。", C.coral);

  slide.addText("解决策略：先按业务流程拆解，再围绕关键接口联调，最后用学习站闭环作为系统核心案例进行验证与展示。", {
    x: 0.85,
    y: 6.55,
    w: 11.65,
    h: 0.32,
    fontSize: 13.5,
    bold: true,
    color: C.ink,
    margin: 0,
  });
  addFooter(slide);
  addPageNum(slide, 9);
  addNotes(
    slide,
    "老师如果问你“项目难点在哪”，别说某个页面难做，直接讲多端联动、数据一致性和联调成本，会更像真实工程问题。"
  );
}

function slideInnovation() {
  const slide = pptx.addSlide();
  slide.background = { color: C.cream };
  addTitleBand(slide, "创新点与项目特色", "INNOVATION");

  addStat(slide, 0.95, 1.55, 2.15, 1.15, "双端", "管理端 + 学生端协同", C.navy);
  addStat(slide, 3.45, 1.55, 2.15, 1.15, "闭环", "学习进度全过程追踪", C.teal);
  addStat(slide, 5.95, 1.55, 2.15, 1.15, "完整", "覆盖业务链条较全", C.coral);
  addStat(slide, 8.45, 1.55, 2.15, 1.15, "扩展", "监控、导出、AI 辅助", C.gold, C.ink);

  addCard(slide, 0.82, 3.15, 3.8, 2.55, "特色 1", "不是单一后台，而是管理端和微信小程序学生端协同，贴近真实培训机构的使用场景。", C.navy);
  addCard(slide, 4.78, 3.15, 3.8, 2.55, "特色 2", "学习站实现了从视频发布、学生观看到后台统计分析的完整闭环，增强了项目展示深度。", C.teal);
  addCard(slide, 8.75, 3.15, 3.8, 2.55, "特色 3", "系统覆盖基础管理、请假考勤、论坛互动、学习统计与系统监控，整体业务链条较完整。", C.coral);

  addFooter(slide);
  addPageNum(slide, 10);
  addNotes(
    slide,
    "这页可以直接对应老师常问的“你的项目创新点在哪里”。核心回答就是：双端协同、学习闭环、业务完整度。"
  );
}

function slideDeficiencies() {
  const slide = pptx.addSlide();
  slide.background = { color: C.white };
  addTitleBand(slide, "不足与后续改进方向", "NEXT");

  addCard(slide, 0.72, 1.48, 4.0, 2.2, "当前不足", "权限控制仍可进一步细化，不同管理角色还可以拥有更精细的菜单与操作权限；消息通知、学习预警和更深入的数据分析能力也仍有提升空间。", C.coral);
  addCard(slide, 4.88, 1.48, 4.0, 2.2, "功能扩展", "后续可增加课程排课、成绩管理、作业管理、学习计划、视频章节、随堂测试、消息提醒和论坛审核等能力。", C.teal);
  addCard(slide, 9.05, 1.48, 3.6, 2.2, "部署与运维", "可进一步结合 Docker、Nginx、HTTPS、日志监控和自动备份，提升系统上线能力。", C.navy);

  addSectionPill(slide, "答辩表达技巧", 0.8, 4.25, C.gold);
  addBulletList(slide, [
    "承认不足时不要回避，但要强调当前版本已经完成核心业务闭环。",
    "改进方向要具体，尽量从“权限、通知、分析、部署”这些可落地维度展开。",
    "回答时建议用“如果继续完善，我会优先做……”的句式，显得更主动。"
  ], { x: 0.8, y: 4.65, w: 7.2, h: 1.9, fontSize: 15 });

  addCard(slide, 8.55, 4.45, 3.95, 1.85, "一句话总结", "本项目已经具备完整演示与答辩价值；如果继续深化，可以从真实上线场景反推，进一步提升安全性、可维护性与实用性。", C.gold);
  addFooter(slide);
  addPageNum(slide, 11);
  addNotes(
    slide,
    "这一页最重要的是态度。承认系统还有提升空间是正常的，但一定要把不足说成“可继续演进”，而不是“做得不够”。"
  );
}

function slideQna() {
  const slide = pptx.addSlide();
  slide.background = { color: C.pale };
  addTitleBand(slide, "高频答辩问题速记", "Q&A");

  const qa = [
    "项目主要做了什么：面向培训机构，完成后台管理端与学生小程序端协同的学员管理平台。",
    "为什么选这个题目：业务场景真实，覆盖前后端、小程序、数据库与联调等综合能力。",
    "项目难点是什么：多端联动、数据一致性，以及学习站进度闭环实现。",
    "创新点是什么：双端协同、学习进度追踪闭环、业务链条完整度较高。",
    "为什么使用 JWT：适合前后端分离场景，前端携带 Token，后端统一解析身份。",
    "如果真实上线还需做什么：HTTPS、权限细化、日志审计、备份、限流和更全面测试。"
  ];

  addBulletList(slide, qa, { x: 0.82, y: 1.52, w: 11.7, h: 4.95, fontSize: 15 });
  addCard(slide, 8.6, 4.95, 3.75, 1.15, "现场应对建议", "遇到不熟悉的细节时，先回到整体设计思路，再说明后续会从参数校验、异常处理和数据一致性角度继续核实。", C.coral);
  addFooter(slide);
  addPageNum(slide, 12);
  addNotes(
    slide,
    "这一页你可以答辩前快速过一遍。真正上场时，不用逐条背，记住关键词和句式即可。"
  );
}

function slideClosing() {
  const slide = pptx.addSlide();
  slide.background = { color: C.navy };
  slide.addShape(pptx.ShapeType.rect, {
    x: 0,
    y: 0,
    w: 13.333,
    h: 7.5,
    line: { color: C.navy, transparency: 100 },
    fill: { color: C.navy },
  });
  slide.addShape(pptx.ShapeType.rect, {
    x: 0.75,
    y: 0.82,
    w: 11.8,
    h: 5.85,
    line: { color: C.gold, width: 1.2 },
    fill: { color: C.white, transparency: 96 },
  });
  slide.addText("总结与答辩结束语", {
    x: 1.15,
    y: 1.35,
    w: 4.2,
    h: 0.45,
    fontSize: 28,
    bold: true,
    color: C.white,
    margin: 0,
  });
  slide.addText("通过本次毕业设计，我完成了一个面向培训机构场景的双端学员管理系统。项目不仅覆盖了基础业务管理，也围绕学习站进度追踪构建了更完整的业务闭环。整个开发过程让我对需求分析、系统设计、接口开发、前端实现、小程序联调和问题排查有了更完整的工程化理解。", {
    x: 1.18,
    y: 2.2,
    w: 10.55,
    h: 1.75,
    fontSize: 17,
    color: C.white,
    valign: "middle",
    margin: 0,
  });
  slide.addText("我的汇报结束，恳请各位老师批评指正。", {
    x: 1.18,
    y: 5.25,
    w: 6.8,
    h: 0.45,
    fontSize: 20,
    bold: true,
    color: C.gold,
    margin: 0,
  });
  slide.addText("Thank You", {
    x: 10.0,
    y: 6.4,
    w: 1.8,
    h: 0.28,
    fontSize: 13,
    italic: true,
    color: "D5E0E6",
    margin: 0,
  });
  addPageNum(slide, 13);
  addNotes(
    slide,
    "结束语尽量简洁，重点突出“项目完成了什么”和“你收获了什么”。最后自然地请老师提问。"
  );
}

async function main() {
  slideCover();
  slideOverview();
  slideArchitecture();
  slideTechStack();
  slideModules();
  slideStudyLoop();
  slideDbApi();
  slideSecurity();
  slideDifficulties();
  slideInnovation();
  slideDeficiencies();
  slideQna();
  slideClosing();

  await pptx.writeFile({ fileName: OUT, compression: true });
  if (!fs.existsSync(OUT)) {
    throw new Error("PPTX 文件生成失败");
  }
  console.log(OUT);
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
