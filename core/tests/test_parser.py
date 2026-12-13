import pytest
from avaledger_core import parse_amount, parse_command

@pytest.mark.parametrize("text,expected",[
 ("پنجاه هزار تومان",50000),("دو میلیون",2000000),("یک میلیون و پانصد هزار",1500000),
 ("بیست و پنج هزار",25000),("سه میلیارد",3000000000),("هزار تومان",1000),
 ("پانصد تومان",500),("نود و نه هزار",99000),("۵۰۰۰۰ تومان",50000),
 ("٥٠٠٠٠",50000),("50,000 تومان",50000),("۵۰٬۰۰۰",50000),("1234567",1234567),
 ("چهارصد و پنجاه هزار",450000),("ده میلیون",10000000)])
def test_amounts(text,expected): assert parse_amount(text)==expected

@pytest.mark.parametrize("text",["هزار هزار تومان","میلیون میلیون","50,00 تومان",
 "1,23,456","بدون عدد","", "صفر تومان"])
def test_ambiguous_rejected(text): assert parse_amount(text) is None

def test_expense_food():
    c=parse_command("پنجاه هزار تومان هزینه ناهار")
    assert (c.amount_toman,c.intent,c.category)==(50000,"EXPENSE","غذا")
def test_income_salary():
    c=parse_command("دو میلیون حقوق گرفتم")
    assert (c.amount_toman,c.intent,c.category)==(2000000,"INCOME","حقوق")
def test_rent():
    c=parse_command("پانصد هزار تومان اجاره دادم")
    assert c.intent=="EXPENSE" and c.category=="اجاره"
def test_no_intent_rejected():
    assert parse_command("پنجاه هزار تومان") is None
def test_arabic_letters_normalized():
    c=parse_command("پنجاه هزار تومان هزينه ناهار")
    assert c is not None and c.amount_toman==50000
def test_digit_expense():
    c=parse_command("۱۲۰۰۰۰ تومان قبض برق پرداخت کردم")
    assert c.amount_toman==120000 and c.category=="قبض"
