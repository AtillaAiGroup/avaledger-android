"""Persian voice-finance command parser — reference core for AvaLedger.

Executable specification mirrored by the Kotlin parser. Rules:
- amounts in تومان, exact int (BigInt in Kotlin);
- digit forms (Persian/Arabic/Latin, thousand separators) and word forms;
- ambiguous input (repeated scale, malformed separators, no intent)
  returns None — never guess an amount.
"""
from __future__ import annotations
import re
from dataclasses import dataclass

ONES={"صفر":0,"یک":1,"دو":2,"سه":3,"چهار":4,"پنج":5,"شش":6,"هفت":7,"هشت":8,"نه":9,
"ده":10,"یازده":11,"دوازده":12,"سیزده":13,"چهارده":14,"پانزده":15,"شانزده":16,
"هفده":17,"هجده":18,"نوزده":19}
TENS={"بیست":20,"سی":30,"چهل":40,"پنجاه":50,"شصت":60,"هفتاد":70,"هشتاد":80,"نود":90}
HUNDREDS={"صد":100,"دویست":200,"سیصد":300,"چهارصد":400,"پانصد":500,"ششصد":600,
"هفتصد":700,"هشتصد":800,"نهصد":900}
SCALES={"هزار":1_000,"میلیون":1_000_000,"میلیارد":1_000_000_000}
INCOME=("حقوق","درآمد","گرفتم","دریافت","فروش","واریز")
EXPENSE=("هزینه","خریدم","پرداخت","خرج","دادم","اجاره","قبض")
CATEGORIES=[(("ناهار","غذا","رستوران"),"غذا"),(("اجاره",),"اجاره"),(("حقوق",),"حقوق"),
(("قبض","برق","آب","گاز"),"قبض"),(("تاکسی","بنزین","مترو"),"حمل‌ونقل"),
(("دارو","دکتر","درمان"),"درمان"),(("کتاب","آموزش","کلاس"),"آموزش")]
_FA="۰۱۲۳۴۵۶۷۸۹"; _AR="٠١٢٣٤٥٦٧٨٩"

def _normalize(text:str)->str:
    return (text.replace("ي","ی").replace("ك","ک").replace("\u200c"," ")
            .replace("‌"," ").strip())

def _digit_value(token:str)->int|None:
    # validate thousand separators: groups of 3 after the first
    raw=token.replace("٬",",")
    if "," in raw:
        parts=raw.split(",")
        if not (1<=len(parts[0])<=3) or any(len(p)!=3 for p in parts[1:]):
            return None
    out=""
    for c in raw.replace(",",""):
        if c in _FA: out+=str(_FA.index(c))
        elif c in _AR: out+=str(_AR.index(c))
        elif c.isdigit(): out+=c
        else: return None
    return int(out) if out else None

def parse_amount(text:str)->int|None:
    text=_normalize(text)
    m=re.search(r"[0-9۰-۹٠-٩][0-9۰-۹٠-٩,٬]*",text)
    if m:
        return _digit_value(m.group(0))
    total=current=0; seen=set(); found=False
    for token in text.split():
        if token in ONES: current+=ONES[token]; found=True
        elif token in TENS: current+=TENS[token]; found=True
        elif token in HUNDREDS: current+=HUNDREDS[token]; found=True
        elif token in SCALES:
            if token in seen: return None
            seen.add(token)
            total+=(current or 1)*SCALES[token]; current=0; found=True
    value=total+current
    return value if found and value>0 else None

@dataclass(frozen=True)
class ParsedCommand:
    amount_toman:int; intent:str; category:str

def parse_command(raw:str)->ParsedCommand|None:
    text=_normalize(raw)
    amount=parse_amount(text)
    if amount is None: return None
    if any(w in text for w in INCOME): intent="INCOME"
    elif any(w in text for w in EXPENSE): intent="EXPENSE"
    else: return None
    category=next((name for words,name in CATEGORIES
                   if any(w in text for w in words)),"متفرقه")
    return ParsedCommand(amount,intent,category)
