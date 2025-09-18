import pandas as pd
import os

# 1. 设置文件夹路径
folder_path = r"学生名单"  # 修改为你的文件夹路径

# 2. 存放所有文件的结果
all_data = []

# 3. 遍历文件夹里的 Excel 文件
for file in os.listdir(folder_path):
    if file.endswith(".xlsx") or file.endswith(".xls"):
        file_path = os.path.join(folder_path, file)
        print(f"正在处理：{file_path}")

        # 读取 Excel，第 10/11 行作为表头
        df = pd.read_excel(file_path, header=[9, 10])

        # 合并两行表头
        df.columns = ['_'.join([str(c) for c in col if str(c) != 'nan']) for col in df.columns]

        # 提取学号 & 姓名 列
        df_extract = df[[col for col in df.columns if "学号" in col or "姓名" in col]]

        # 增加一个来源文件列
        df_extract["来源文件"] = file

        # 收集结果
        all_data.append(df_extract)

# 4. 合并并导出 CSV
if all_data:
    result = pd.concat(all_data, ignore_index=True)
    result.to_csv("学号姓名汇总.csv", index=False, encoding="utf-8-sig")  # 用 utf-8-sig 防止中文乱码
    print("✅ 已生成：学号姓名汇总.csv")
else:
    print("⚠️ 没有找到符合条件的 Excel 文件")
