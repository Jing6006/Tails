from docx import Document
from pathlib import Path
import re


DOC = Path(r"D:\Student\Java\Tails\.codex_tmp\review.docx")
OUT = Path(r"D:\桌面\论文审查清单.md")


def clean(text: str) -> str:
    return " ".join((text or "").split())


def pt(value):
    try:
        return round(value.pt, 1) if value is not None else None
    except Exception:
        return None


def add_issue(issues, level, category, location, detail, suggestion=""):
    issues.append(
        {
            "level": level,
            "category": category,
            "location": location,
            "detail": detail,
            "suggestion": suggestion,
        }
    )


def para_fmt(paragraph):
    pf = paragraph.paragraph_format
    font = paragraph.runs[0].font if paragraph.runs else paragraph.style.font
    return {
        "align": pf.alignment,
        "before": pt(pf.space_before),
        "after": pt(pf.space_after),
        "size": pt(font.size) if font.size else pt(paragraph.style.font.size),
    }


def main():
    doc = Document(str(DOC))
    issues = []

    expected_header = "河南工程学院本科毕业设计（论文）"
    for i, sec in enumerate(doc.sections, 1):
        text = " | ".join(clean(p.text) for p in sec.header.paragraphs if clean(p.text))
        if text != expected_header:
            add_issue(
                issues,
                "高",
                "页眉",
                f"节 {i}",
                f"页眉当前为“{text}”，不符合要求“{expected_header}”。",
                "统一修改页眉文字，并确保为小五号宋体居中。",
            )

    heading1 = []
    heading2 = []
    heading3 = []
    body = []
    toc = []
    figcaps = []
    tabcaps = []

    for idx, p in enumerate(doc.paragraphs, 1):
        text = clean(p.text)
        style_name = p.style.name if p.style is not None else ""
        if not text:
            continue
        if style_name in ("Heading 1", "标题 1"):
            heading1.append((idx, p, text))
        if style_name in ("Heading 2", "标题 2"):
            heading2.append((idx, p, text))
        if style_name in ("Heading 3", "标题 3"):
            heading3.append((idx, p, text))
        if style_name in ("Body Text", "正文", "Normal", "Normal (Web)"):
            body.append((idx, p, text))
        if style_name.startswith("toc") or style_name.startswith("目录"):
            toc.append((idx, p, text))
        if text.startswith("图"):
            figcaps.append((idx, p, text))
        if text.startswith("表") or text.startswith("续表"):
            tabcaps.append((idx, p, text))

    for idx, p, text in heading1:
        fmt = para_fmt(p)
        if text == "致谢" and p.style.name not in ("Heading 1", "标题 1"):
            add_issue(
                issues,
                "高",
                "致谢标题",
                f"段落 {idx}",
                f"“致谢”当前样式为 {p.style.name}，不符合学校要求。",
                "改为标题 1/一级章标题样式。",
            )
        if text == "致谢" and (fmt["align"] != 1 or fmt["before"] != 24.0 or fmt["after"] != 18.0):
            add_issue(
                issues,
                "中",
                "致谢标题",
                f"段落 {idx}",
                f"“致谢”段落格式可能仍不完全符合要求：对齐={fmt['align']}，段前={fmt['before']}，段后={fmt['after']}。",
                "设置为黑体加粗三号、居中、段前24磅、段后18磅。",
            )

    for idx, p, text in heading2:
        fmt = para_fmt(p)
        if fmt["align"] not in (0, None):
            add_issue(issues, "中", "一级标题", f"段落 {idx}", f"一级标题“{text}”未左对齐。", "改为左对齐。")
        if fmt["before"] not in (24.0, None) or fmt["after"] not in (6.0, None):
            add_issue(
                issues,
                "中",
                "一级标题",
                f"段落 {idx}",
                f"一级标题“{text}”段前/段后可能不符合要求：段前={fmt['before']}，段后={fmt['after']}。",
                "设置为段前24磅、段后6磅。",
            )

    for idx, p, text in heading3:
        fmt = para_fmt(p)
        if fmt["align"] not in (0, None):
            add_issue(issues, "中", "二级标题", f"段落 {idx}", f"二级标题“{text}”未左对齐。", "改为左对齐。")
        if fmt["before"] not in (12.0, None) or fmt["after"] not in (6.0, None):
            add_issue(
                issues,
                "中",
                "二级标题",
                f"段落 {idx}",
                f"二级标题“{text}”段前/段后可能不符合要求：段前={fmt['before']}，段后={fmt['after']}。",
                "设置为段前12磅、段后6磅。",
            )

    normal_like = [(idx, text, p.style.name) for idx, p, text in body if p.style.name in ("Normal", "Normal (Web)")]
    for idx, text, style_name in normal_like[:80]:
        add_issue(
            issues,
            "中",
            "正文样式",
            f"段落 {idx}",
            f"正文“{text[:30]}...”使用了 {style_name}，正文样式不统一。",
            "统一改为正文样式（宋体小四、英文和数字 Times New Roman、1.5倍行距、两端对齐）。",
        )
    if len(normal_like) > 80:
        add_issue(
            issues,
            "低",
            "正文样式",
            "全文多处",
            f"仍有 {len(normal_like)} 处正文使用 Normal/Normal (Web) 样式。",
            "统一正文样式。",
        )

    for idx, p, text in toc:
        if "本系统的开发环境与主要工具配置如下。" in text:
            add_issue(
                issues,
                "高",
                "目录",
                f"目录段落 {idx}",
                "目录中混入了正文“本系统的开发环境与主要工具配置如下。”。",
                "将该正文恢复为正文样式/正文级别，并重新更新目录。",
            )
        if "6.6.1 测试环境" in text:
            add_issue(
                issues,
                "高",
                "目录",
                f"目录段落 {idx}",
                "目录出现“6.6.1 测试环境”，编号错误。",
                "检查对应标题编号并重新更新目录。",
            )
        if "6.3.2 学员与基础数据管理模块测试（3）测试学员基础数据的增删改查情况" in text:
            add_issue(
                issues,
                "高",
                "目录",
                f"目录段落 {idx}",
                "目录中“6.3.2”标题与后续正文粘连到同一个目录项。",
                "将 6.3.2 设置为独立标题段落，正文另起一段，再更新目录。",
            )

    sub63 = []
    for idx, p, text in heading3:
        match = re.match(r"^6\.3\.(\d+)\s+(.+)$", text)
        if match:
            sub63.append((idx, int(match.group(1)), text))
    if sub63:
        nums = [n for _, n, _ in sub63]
        expected = list(range(min(nums), max(nums) + 1))
        if nums != expected:
            add_issue(
                issues,
                "高",
                "测试编号",
                "第6章 6.3 节",
                f"测试子节编号不连贯，当前为 {nums}。",
                "补齐缺失编号或重排测试子节编号。",
            )

    sec63_zone = False
    enum_counts = []
    for idx, p in enumerate(doc.paragraphs, 1):
        text = clean(p.text)
        if text == "6.3 测试用例设计":
            sec63_zone = True
        elif re.match(r"^6\.4\s+", text):
            sec63_zone = False
        if not sec63_zone or not text:
            continue
        heading = re.match(r"^6\.3\.(\d+)\s+(.+)$", text)
        if heading:
            enum_counts.append((text, []))
            continue
        enum = re.match(r"^（(\d+)）", text)
        if enum and enum_counts:
            enum_counts[-1][1].append(int(enum.group(1)))
    for sec, nums in enum_counts:
        if nums:
            expected = list(range(1, max(nums) + 1))
            if nums != expected:
                add_issue(
                    issues,
                    "中",
                    "测试用例编号",
                    sec,
                    f"节内测试用例序号不连贯，当前为 {nums}。",
                    "补齐或重排该节内的（1）（2）（3）序号。",
                )

    for idx, p, text in figcaps:
        if not re.match(r"^图\s+\d+-\d+\s+.+$", text):
            add_issue(issues, "中", "图题", f"段落 {idx}", f"图题“{text}”格式不统一。", "统一为“图 x-x 标题”格式。")
    for idx, p, text in tabcaps:
        if not re.match(r"^(表|续表)\s+\d+-\d+(\s+.+)?$", text):
            add_issue(issues, "中", "表题", f"段落 {idx}", f"表题“{text}”格式不统一。", "统一为“表 x-x 标题”或“续表 x-x”格式。")

    patterns = [
        ("登录登录", "存在重复词“登录登录”。"),
        ("管理端端", "存在重复词“管理端端”。"),
        ("给与", "“给与”通常应为“给予”。"),
        ("岁月兵谢", "疑似错字“岁月兵谢”，建议人工核对。"),
    ]
    for idx, p in enumerate(doc.paragraphs, 1):
        text = clean(p.text)
        for pat, detail in patterns:
            if pat in text:
                add_issue(issues, "中", "文字问题", f"段落 {idx}", f"{detail} 原文：{text[:60]}", "人工核对并修正。")
        if text == "致谢" and p.style.name not in ("Heading 1", "标题 1"):
            add_issue(
                issues,
                "高",
                "致谢标题",
                f"段落 {idx}",
                f"“致谢”当前样式为 {p.style.name}，不符合学校要求。",
                "改为标题 1/一级章标题样式。",
            )
        if "6.3.2 学员与基础数据管理模块测试（3）测试学员基础数据的增删改查情况" in text:
            add_issue(
                issues,
                "高",
                "标题与正文粘连",
                f"段落 {idx}",
                "“6.3.2”标题与后续正文粘在同一段中。",
                "将标题单独成段，正文另起一段。",
            )

    order = {"高": 0, "中": 1, "低": 2}
    issues_sorted = sorted(issues, key=lambda x: order.get(x["level"], 9))
    high = sum(1 for x in issues_sorted if x["level"] == "高")
    med = sum(1 for x in issues_sorted if x["level"] == "中")
    low = sum(1 for x in issues_sorted if x["level"] == "低")

    lines = []
    lines.append("# 论文审查清单")
    lines.append("")
    lines.append("- 检查对象：`D:/桌面/GPT论文.docx`")
    lines.append(f"- 共发现问题：`{len(issues_sorted)}` 项")
    lines.append("")
    lines.append("## 检查范围")
    lines.append("- 全文标题、正文样式与学校格式要求的一致性")
    lines.append("- 页眉、目录、图题、表题格式")
    lines.append("- 第 6 章测试标题编号与节内测试用例编号连贯性")
    lines.append("- 明显错字、重复词与标题/正文粘连问题")
    lines.append("")
    lines.append("## 问题清单")
    if not issues_sorted:
        lines.append("- 未发现明显问题。")
    else:
        for i, item in enumerate(issues_sorted, 1):
            lines.append(f"### {i}. [{item['level']}] {item['category']}")
            lines.append(f"- 位置：{item['location']}")
            lines.append(f"- 问题：{item['detail']}")
            if item["suggestion"]:
                lines.append(f"- 建议：{item['suggestion']}")
            lines.append("")
    lines.append("## 汇总")
    lines.append(f"- 高优先级：{high} 项")
    lines.append(f"- 中优先级：{med} 项")
    lines.append(f"- 低优先级：{low} 项")
    lines.append("")
    lines.append("## 优先修改建议")
    lines.append("- 先修第 6 章目录与“6.3.2”标题/正文粘连问题。")
    lines.append("- 再统一“致谢”标题样式与全文正文样式。")
    lines.append("- 最后统一图表题注格式，并做一轮错字人工复核。")

    OUT.write_text("\n".join(lines), encoding="utf-8-sig")
    print(f"已生成：{OUT}")
    print(f"总计：{len(issues_sorted)}，高：{high}，中：{med}，低：{low}")


if __name__ == "__main__":
    main()
