#!/usr/bin/env python3
import argparse
import shutil
import pandas as pd
from pathlib import Path
from datetime import datetime
import subprocess
import logging
import sys
from bs4 import BeautifulSoup
import markdown

# 配置日志
logging.basicConfig(
    level=logging.INFO,
    format="[%(levelname)s] %(asctime)s - %(message)s",
    handlers=[logging.StreamHandler()]
)

def copy_deseq_results(src_dir: Path, download_dir: Path) -> Path:
    """复制完整DESeq2结果到下载目录"""
    try:
        dest_dir = download_dir / "DESeq2_Results"
        if dest_dir.exists():
            shutil.rmtree(dest_dir)
            logging.warning(f"已清除旧结果目录: {dest_dir}")
        logging.info(f"🗂  准备复制目录:\n源路径: {src_dir}\n目标路径: {dest_dir}")
        shutil.copytree(src_dir, dest_dir)
        logging.info(f"成功复制分析结果到: {dest_dir}")
        return dest_dir
    except Exception as e:
        logging.error(f"结果复制失败: {str(e)}")
        raise

class ReportGenerator:
    def __init__(self, deseq_dir: Path, output_dir: Path):
        self.deseq_dir = deseq_dir.resolve()
        self.output_dir = output_dir.resolve()
        self.report_time = datetime.now().strftime("%Y-%m-%d %H:%M")

        # 自动创建输出目录
        self.output_dir.mkdir(parents=True, exist_ok=True)

    def _generate_md_content(self, results_dir: Path) -> str:
        """生成Markdown报告内容"""
        content = [
            f"# RNA-seq差异分析报告\n**生成时间**: {self.report_time}",
            "## 分析结果概览"
        ]

        # 添加目录结构
        try:
            tree_cmd = f"tree -h {results_dir} -P '*.csv|*.png' -I '*.log|*.tmp'"
            tree_output = subprocess.check_output(
                tree_cmd, shell=True, text=True, stderr=subprocess.DEVNULL
            )
            content.extend(["```", tree_output, "```"])
        except Exception as e:
            logging.warning(f"目录结构生成失败: {str(e)}")

        # 处理每个比较组
        for comp_dir in sorted(results_dir.glob("* vs *")):
            if comp_dir.is_dir():
                content.append(f"## {comp_dir.name.replace('_', ' ').upper()}")
                content.extend(self._process_comparison(comp_dir))

        return "\n".join(content)

    def _process_comparison(self, comp_dir: Path) -> list:
        """处理单个比较组"""
        section = []

        # 统计信息
        sig_file = comp_dir / "significant_genes.csv"
        if sig_file.exists():
            try:
                df = pd.read_csv(sig_file)
                stats = {
                    'total': len(df),
                    'up': sum(df.log2FoldChange > 0),
                    'down': sum(df.log2FoldChange < 0)
                }
                section.extend([
                    f"- **差异基因总数**: {stats['total']}",
                    f"- 上调基因 (log2FC > 1): {stats['up']}",
                    f"- 下调基因 (log2FC < -1): {stats['down']}\n"
                ])
            except Exception as e:
                logging.error(f"读取统计文件失败: {sig_file} - {str(e)}")

        # 可视化部分
        section.append("### 可视化结果")
        for plot in ['volcano.png', 'heatmap.png']:
            plot_path = comp_dir / plot
            if plot_path.exists():
                rel_path = str(plot_path.relative_to(self.output_dir)).replace(" ", "%20")
                section.append(f"![]({rel_path})")

        return section

    def _convert_to_html(self, md_content: str) -> str:
        """将Markdown转换为带样式的HTML"""
        # 基础转换
        html_content = markdown.markdown(md_content)

        # 添加样式和结构
        soup = BeautifulSoup(html_content, 'html.parser')

        # 添加全局样式
        style = """
        <style>
            body { font-family: Arial, sans-serif; line-height: 1.6; max-width: 1200px; margin: 0 auto; padding: 20px; }
            h1 { color: #2c3e50; border-bottom: 2px solid #3498db; padding-bottom: 0.3em; }
            h2 { color: #34495e; margin-top: 1.5em; }
            ul { padding-left: 1.5em; }
            .plot-container {
                max-width: 800px;        # 容器最大宽度
                margin: 20px auto;       # 上下边距20px，水平居中
                padding: 10px;           # 内边距减少
                background: white;
                border-radius: 8px;
                box-shadow: 0 2px 12px rgba(0,0,0,0.1);
            }
            .plot-container img {
                width: 100%;             # 撑满容器宽度
                height: auto;            # 高度自适应
                display: block;          # 消除默认间隙
                border: 1px solid #eee;
                border-radius: 4px;
            }
            pre {
                background: #f8f9fa;
                padding: 15px;
                border-radius: 6px;
                overflow-x: auto;
            }
        </style>
        """

        # 构建完整HTML
        full_html = f"""
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8">
            <title>RNA-seq分析报告 - {self.report_time}</title>
            {style}
        </head>
        <body>
            {soup.prettify()}
        </body>
        </html>
        """

        # 优化图片显示
        optimized_html = full_html.replace('<img', '<div class="plot-container"><img').replace('/>', '/></div>')
        return optimized_html

    def generate_report(self):
        """生成完整报告工作流"""
        try:
            results_dir = self.deseq_dir

            # 生成Markdown
            md_content = self._generate_md_content(results_dir)
            md_path = self.output_dir / "Analysis_Report.md"
            md_path.write_text(md_content)
            logging.info(f"Markdown报告生成 → {md_path}")

            # 生成HTML
            html_content = self._convert_to_html(md_content)
            html_path = self.output_dir / "Analysis_Report.html"
            html_path.write_text(html_content)
            logging.info(f"HTML报告生成 → {html_path}")

            return html_path

        except Exception as e:
            logging.error(f"报告生成失败: {str(e)}")
            sys.exit(1)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description="RNA-seq分析报告生成器")
    parser.add_argument('-i', '--input', type=Path, required=True,
                        help="DESeq2结果目录路径")
    parser.add_argument('-o', '--output', type=Path, default=Path('report_output'),
                        help="报告输出目录路径")

    args = parser.parse_args()

    if not args.input.exists():
        logging.error(f"输入目录不存在: {args.input}")
        sys.exit(1)

    generator = ReportGenerator(args.input, args.output)
    final_report = generator.generate_report()

    logging.info(f"""
    ================= 报告生成完成 =================
    HTML报告路径: {final_report}
    可通过以下命令查看:
        xdg-open {final_report}
    ==============================================
    """)