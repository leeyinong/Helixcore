# script/krona.py
import logging
from pathlib import Path
import subprocess
import pandas as pd
import plotly.express as px
import numpy as np
from typing import List

DOMAIN_COLORS = {
    'Bacteria': '#2E86C1',
    'Archaea': '#FF6B6B',
    'Eukaryota': '#28B463',
    'Viruses': '#8E44AD',
    'Unclassified': '#E74C3C',
    'Other': '#7B7D7D'
}

# 样式常量
CHART_STYLE = {
    "margin": dict(l=120, r=30, t=140, b=80),
    "title_y": 0.88,
    "db_annotation": {
        "x": 0.05,
        "y": 1.15,
        "font": dict(size=11, color="#2C3E50", family="Arial"),
        "bgcolor": "rgba(255,255,255,0.9)"
    },
    "method_annotation": {
        "y": -0.35,
        "font": dict(size=10, color="#7F8C8D")
    }
}


def extract_domains(report: Path, min_percent: float) -> pd.DataFrame:
    """从单个报告中提取域级别数据"""
    try:
        df = pd.read_csv(report, sep='\t', comment='#', header=None,
                         names=['percent', 'reads', 'added', 'rank', 'taxid', 'name'])
        if df.empty:
            return pd.DataFrame()

        domains = df[df['rank'].isin(['D', 'U'])].copy()
        domains['name'] = np.where(
            domains['rank'] == 'U',
            'Unclassified',
            domains['name'].str.strip()
        )
        domains['fraction'] = domains['percent'] / 100

        valid_domains = domains[domains['fraction'] >= min_percent]
        other_percent = 1 - valid_domains['fraction'].sum()

        data = []
        for _, row in valid_domains.iterrows():
            data.append({'domain': row['name'], 'percent': row['fraction']})

        if other_percent > 0:
            data.append({'domain': 'Other', 'percent': other_percent})

        result = pd.DataFrame(data)
        result['sample'] = report.parent.parent.name
        return result

    except Exception as e:
        logging.error(f"解析文件 {report} 失败: {str(e)}", exc_info=True)
        return pd.DataFrame()


def generate_combined_plot(all_data: pd.DataFrame, output_path: Path):
    """生成合并的域组成柱状图"""
    try:
        if all_data.empty:
            logging.warning("无有效数据生成柱状图")
            fig = px.bar(title="No Data Available")
            fig.add_annotation(
                text="No contamination data detected",
                x=0.5, y=0.5,
                showarrow=False,
                font=dict(size=20, color="red")
            )
            fig.write_html(output_path)
            return

        all_data['domain'] = all_data['domain'].apply(
            lambda x: x if x in DOMAIN_COLORS else 'Other'
        )

        fig = px.bar(
            all_data,
            x='percent',
            y='sample',
            color='domain',
            orientation='h',
            title="<b>Contamination Profile of Sequencing Samples</b><br><sub>Based on Kraken2 Taxonomic "
                  "Classification Results</sub>",
            labels={'percent': 'Read Proportion', 'sample': 'Sample'},
            color_discrete_map=DOMAIN_COLORS,
            barmode='stack',
            height=400 + 30 * len(all_data['sample'].unique())
        )

        # 添加数据库信息
        fig.add_annotation(
            text=(
                "<b>Reference Database:</b> k2_standard_20230605.tar.gz<br>"
                "<b>Sequence composition:</b> Archaeal, bacterial, viral, plasmid,"
                "Homo sapiens, and UniVec_Core sequences from RefSeq"
            ),
            xref="paper",
            yref="paper",
            showarrow=False,
            align="left",
            **CHART_STYLE["db_annotation"]
        )

        # 分析方法标注
        fig.add_annotation(
            text="Analytical method：Kraken2(v2.1.3)+Bracken(v3.1)",
            x=0.5,
            xref="paper",
            yref="paper",
            showarrow=False,
            **CHART_STYLE["method_annotation"]
        )

        # 布局设置
        fig.update_layout(
            legend_title='Domain',
            xaxis=dict(tickformat=".2%", range=[0, 1.05]),
            margin=CHART_STYLE["margin"],
            title_y=CHART_STYLE["title_y"],
            hovermode='y unified'
        )

        fig.write_html(output_path)
        logging.info(f"已生成合并柱状图: {output_path}")

    except Exception as e:
        logging.error(f"生成柱状图失败: {str(e)}", exc_info=True)


def generate_krona_report(output_dir: Path, download_dir: Path, config: dict):
    try:
        download_dir.mkdir(parents=True, exist_ok=True)

        bracken_reports = list(output_dir.glob("**/*_kraken_report_bracken_species.txt"))
        kraken_reports = list(output_dir.glob("**/*_kraken_report.txt"))
        if not bracken_reports:
            raise FileNotFoundError("未找到任何Bracken报告文件")

        # 生成Krona报告
        krona_path = download_dir / "kraken2_krona_report.html"
        subprocess.run([
            "ktImportTaxonomy",
            "-o", str(krona_path),
            *[arg for r in bracken_reports for arg in ("-n", r.stem.split('_')[0], str(r))]
        ], check=True)
        logging.info(f"Krona报告已生成: {krona_path}")

        # 处理域级别数据
        min_percent = config.get('min_percent', 0.00001)
        all_data = pd.concat(
            (extract_domains(r, min_percent) for r in kraken_reports),
            ignore_index=True
        )

        if not all_data.empty:
            generate_combined_plot(all_data, download_dir / "kraken2_report.html")
        else:
            logging.warning("所有Kraken报告均无有效域数据")

    except subprocess.CalledProcessError as e:
        logging.error(f"Krona命令执行失败: {e.stderr.decode()}")
    except Exception as e:
        logging.error(f"运行失败: {str(e)}", exc_info=True)
