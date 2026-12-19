import zipfile,sys,shutil,pathlib,hashlib,re
root=pathlib.Path(sys.argv[1])
stage=pathlib.Path(sys.argv[2])
if (stage/'KingdomCard.jar').resolve() == (root/'KingdomCard.jar').resolve() or (stage/'KingdomCard.jar').exists():
 raise SystemExit('Choose a new staging directory. Never overwrite the installed JAR.')
if not (stage/'classes/cardgame/BattlePanel.class').is_file():
 raise SystemExit('Compile the patch first.')
changes={p.relative_to(stage/name).as_posix():p for name in ['classes','assets'] for p in (stage/name).rglob('*') if p.is_file()}
def rebuild():
 with zipfile.ZipFile(root/'KingdomCard.jar') as source, zipfile.ZipFile(stage/'KingdomCard.jar','w',8,compresslevel=1) as dest:
  for item in source.infolist():
   if item.filename not in changes:
    with source.open(item) as src,dest.open(item.filename,'w') as dst:shutil.copyfileobj(src,dst,1024*512)
  for path,p in changes.items():
   dest.write(p,path)
 with zipfile.ZipFile(stage/'KingdomCard.jar') as check:
  names=set(check.namelist())
  assert len(names)==len(check.namelist()) and check.testzip() is None
  missing=set()
  for name in names:
   if name.endswith('.class'):
    for ref in re.findall(rb'cardgame/[A-Za-z0-9_$]+',check.read(name)):
     if ref.decode()+'.class' not in names and ref.decode().split('/')[1][:1].isupper():missing.add(ref)
  print('entries',len(names),'updated',len(changes),'class checks',missing)
  assert not missing, missing
  assert 'cardgame/ScenePlaylist.class' in names and 'cardgame/ScenePlaylist$ShopVisit.class' in names
  assert len([x for x in names if x.startswith('cardgame/bgm/') and x.endswith('.wav')])==13
if __name__=='__main__':rebuild()

