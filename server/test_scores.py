import tempfile,threading,json,urllib.request,urllib.error
import leaderboard as app
with tempfile.TemporaryDirectory() as tmp:
 app.DB=tmp+'/tmp.db'
 srv=app.ThreadingHTTPServer(('127.0.0.1',0),app.Scores)
 threading.Thread(target=srv.serve_forever,daemon=True).start()
 def request(n=None,k='a'):
  data=None if n is None else json.dumps({'key':k*32,'score':n}).encode()
  with urllib.request.urlopen('http://127.0.0.1:%d/v1/classic'%srv.server_port,data,timeout=3) as f:return json.load(f)
 assert request()['board']==[]
 name=request(23)['me']
 assert request(16)['board']==[[name,23]]
 assert request(48,'b')['board'][0][1]==48
 assert request(56)['board'][0]==[name,56]
 for n in (-1,0,100000,'5',True):
  try:request(n);raise AssertionError()
  except urllib.error.HTTPError as e:assert e.code==400
 srv.shutdown();srv.server_close();print('Skor servisi OK')
