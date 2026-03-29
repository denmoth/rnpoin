import os
import json
from deep_translator import GoogleTranslator

base_strings = {
    "item.rnpoin.region_charter": "Region Charter",
    "rnpoin.message.rename_limit_reached": "You have reached the maximum number of renames for this region.",
    
    "rnpoin.word.adj.great": "Great",
    "rnpoin.word.adj.lesser": "Lesser",
    "rnpoin.word.adj.old": "Old",
    "rnpoin.word.adj.new": "New",
    "rnpoin.word.adj.high": "High",
    "rnpoin.word.adj.far": "Far",
    "rnpoin.word.adj.whispering": "Whispering",
    "rnpoin.word.adj.dark": "Dark",
    "rnpoin.word.adj.emerald": "Emerald",
    "rnpoin.word.adj.mossy": "Mossy",
    "rnpoin.word.adj.silent": "Silent",
    "rnpoin.word.adj.dense": "Dense",
    "rnpoin.word.adj.jagged": "Jagged",
    "rnpoin.word.adj.windy": "Windy",
    "rnpoin.word.adj.cloud": "Cloud",
    "rnpoin.word.adj.frosty": "Frosty",
    "rnpoin.word.adj.majestic": "Majestic",
    "rnpoin.word.adj.cold": "Cold",
    "rnpoin.word.adj.scorched": "Scorched",
    "rnpoin.word.adj.burning": "Burning",
    "rnpoin.word.adj.dusty": "Dusty",
    "rnpoin.word.adj.endless": "Endless",
    "rnpoin.word.adj.dry": "Dry",
    "rnpoin.word.adj.murky": "Murky",
    "rnpoin.word.adj.fetid": "Fetid",
    "rnpoin.word.adj.gloomy": "Gloomy",
    "rnpoin.word.adj.sinking": "Sinking",
    "rnpoin.word.adj.dank": "Dank",
    
    "rnpoin.word.res.rich": "Rich",
    "rnpoin.word.res.barren": "Barren",
    "rnpoin.word.res.fertile": "Fertile",
    "rnpoin.word.res.stony": "Stony",
    "rnpoin.word.res.timber": "Timber",
    "rnpoin.word.res.lumber": "Lumber",
    "rnpoin.word.res.wood": "Wood",
    "rnpoin.word.res.oak": "Oak",
    "rnpoin.word.res.birch": "Birch",
    "rnpoin.word.res.game": "Game",
    "rnpoin.word.res.iron": "Iron",
    "rnpoin.word.res.coal": "Coal",
    "rnpoin.word.res.stone": "Stone",
    "rnpoin.word.res.granite": "Granite",
    "rnpoin.word.res.gold": "Gold",
    "rnpoin.word.res.copper": "Copper",
    "rnpoin.word.res.sand": "Sand",
    "rnpoin.word.res.cactus": "Cactus",
    "rnpoin.word.res.oil": "Oil",
    "rnpoin.word.res.salt": "Salt",
    "rnpoin.word.res.peat": "Peat",
    "rnpoin.word.res.slime": "Slime",
    "rnpoin.word.res.mud": "Mud",
    "rnpoin.word.res.reed": "Reed",
    "rnpoin.word.res.coral": "Coral",
    "rnpoin.word.res.pearl": "Pearl",
    "rnpoin.word.res.fish": "Fish",
    
    "rnpoin.word.noun.lands": "Lands",
    "rnpoin.word.noun.expanse": "Expanse",
    "rnpoin.word.noun.region": "Region",
    "rnpoin.word.noun.territory": "Territory",
    "rnpoin.word.noun.woods": "Woods",
    "rnpoin.word.noun.forest": "Forest",
    "rnpoin.word.noun.grove": "Grove",
    "rnpoin.word.noun.thicket": "Thicket",
    "rnpoin.word.noun.canopy": "Canopy",
    "rnpoin.word.noun.peaks": "Peaks",
    "rnpoin.word.noun.mountains": "Mountains",
    "rnpoin.word.noun.cliffs": "Cliffs",
    "rnpoin.word.noun.highlands": "Highlands",
    "rnpoin.word.noun.summit": "Summit",
    "rnpoin.word.noun.crags": "Crags",
    "rnpoin.word.noun.sands": "Sands",
    "rnpoin.word.noun.desert": "Desert",
    "rnpoin.word.noun.wastes": "Wastes",
    "rnpoin.word.noun.dunes": "Dunes",
    "rnpoin.word.noun.barrens": "Barrens",
    "rnpoin.word.noun.swamp": "Swamp",
    "rnpoin.word.noun.bog": "Bog",
    "rnpoin.word.noun.marsh": "Marsh",
    "rnpoin.word.noun.mire": "Mire",
    "rnpoin.word.noun.fen": "Fen",
    "rnpoin.word.noun.ocean": "Ocean",
    "rnpoin.word.noun.sea": "Sea",
    "rnpoin.word.noun.depths": "Depths",
    "rnpoin.word.noun.waters": "Waters",
    
    "rnpoin.word.prefix.west": "West",
    "rnpoin.word.prefix.east": "East",
    "rnpoin.word.prefix.north": "North",
    "rnpoin.word.prefix.south": "South",
    "rnpoin.word.prefix.upper": "Upper",
    "rnpoin.word.prefix.lower": "Lower"
}

# 46 diverse languages including meme ones (e.g., lol_us)
# GoogleTranslate only supports actual languages. For meme ones we will use english fallback.
lang_codes = {
    "ru_ru": "ru",
    "uk_ua": "uk",
    "be_by": "be",
    "es_es": "es",
    "fr_fr": "fr",
    "de_de": "de",
    "it_it": "it",
    "pt_br": "pt",
    "zh_cn": "zh-CN",
    "ja_jp": "ja",
    "ko_kr": "ko",
    "ar_sa": "ar",
    "hi_in": "hi",
    "pl_pl": "pl",
    "cs_cz": "cs",
    "nl_nl": "nl",
    "sv_se": "sv",
    "fi_fi": "fi",
    "da_dk": "da",
    "no_no": "no",
    "tr_tr": "tr",
    "th_th": "th",
    "vi_vn": "vi",
    "el_gr": "el",
    "he_il": "iw",
    "hu_hu": "hu",
    "ro_ro": "ro",
    "sk_sk": "sk",
    "bg_bg": "bg",
    "hr_hr": "hr",
    "sr_sp": "sr",
    "lt_lt": "lt",
    "lv_lv": "lv",
    "et_ee": "et",
    "id_id": "id",
    "ms_my": "ms",
    "tl_ph": "tl",
    "ur_pk": "ur",
    "fa_ir": "fa",
    "en_us": "en",
    "en_gb": "en",
    "lol_us": "en",
    "en_ud": "en", # upside down
    "qya_aa": "en", # quenya
    "tlh_aa": "en" # klingon
}

os.makedirs("src/main/resources/assets/rnpoin/lang", exist_ok=True)

import time

import concurrent.futures

def process_lang(mc_lang, google_lang):
    out_dict = {}
    print(f"Translating for {mc_lang}...")
    
    if google_lang == "en":
        out_dict = base_strings.copy()
        if mc_lang == "lol_us":
            for k, v in out_dict.items():
                out_dict[k] = v.upper() + " BOI"
    else:
        try:
            translator = GoogleTranslator(source='en', target=google_lang)
            keys = list(base_strings.keys())
            values = list(base_strings.values())
            translated_values = translator.translate_batch(values)
            for i in range(len(keys)):
                out_dict[keys[i]] = translated_values[i].title()
        except Exception as e:
            print(f"Failed to translate {mc_lang}: {e}")
            out_dict = base_strings.copy()
            
    with open(f"src/main/resources/assets/rnpoin/lang/{mc_lang}.json", "w", encoding="utf-8") as f:
        json.dump(out_dict, f, ensure_ascii=False, indent=2)

with concurrent.futures.ThreadPoolExecutor(max_workers=10) as executor:
    futures = [executor.submit(process_lang, mc_lang, google_lang) for mc_lang, google_lang in lang_codes.items()]
    concurrent.futures.wait(futures)

print("Done generating 45+ languages!")
