from pathlib import Path
import re

cells = []
year, month, days_in_month = 2026, 5, 31
start_col = 5  # Fri
prev_days = 30
for cell in range(42):
    di = cell - start_col
    if di < 0:
        cells.append(str(prev_days + di + 1))
    elif di >= days_in_month:
        cells.append(str(di - days_in_month + 1))
    else:
        cells.append(str(di + 1))

path = Path("app/src/main/res/layout/widget_calendar.xml")
text = path.read_text(encoding="utf-8")
text = text.replace(
    'android:id="@+id/widget_month_title"',
    'android:id="@+id/widget_month_title"\n        android:text="2026년 5월"',
    1,
)
for i, day in enumerate(cells):
    r, c = divmod(i, 7)
    pid = f"w_n{r}{c}"
    pattern = f'android:id="@+id/{pid}"'
    if pattern not in text:
        raise SystemExit(f"missing {pid}")
    text = text.replace(
        pattern,
        f'{pattern}\n                        android:text="{day}"',
        1,
    )
path.write_text(text, encoding="utf-8")
print("patched widget_calendar.xml")
