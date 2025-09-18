import pandas as pd

file_path = r"全校工号0828.xlsx"
output_path = r"output.csv"

# 读取前7行 A-D 列
df = pd.read_excel(file_path, usecols=[0,1,2], header=0)

# 输出 CSV，保留原样
df.to_csv(output_path, index=False, encoding="utf-8-sig")
print(f"已生成 {output_path} ✅")

