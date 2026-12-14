"""Hopla classic leaderboard. Place behind a TLS proxy. Python 3.10+."""
from http.server import ThreadingHTTPServer,BaseHTTPRequestHandler
import sqlite3,json,time,secrets,hashlib,os,contextlib
DB=os.environ.get('HOPLA_DB','scores.sqlite3')
def connect():
 db=sqlite3.connect(DB,timeout=4)
 db.execute("CREATE TABLE IF NOT EXISTS scores(id TEXT PRIMARY KEY, name TEXT, best INTEGER, changed INTEGER)")
 return db
class Scores(BaseHTTPRequestHandler):
 def respond(self,status,body):
  data=json.dumps(body).encode()
  self.send_response(status)
  self.send_header('Content-Type','application/json')
  self.send_header('Content-Length',str(len(data)))
  self.send_header('Cache-Control','no-store')
  self.end_headers();self.wfile.write(data)
 def do_GET(self):self.process(False)
 def do_POST(self):self.process(True)
 def process(self,post):
  if self.path!='/v1/classic':return self.respond(404,{})
  me=''
  try:
   with contextlib.closing(connect()) as db,db:
    if post:
     size=int(self.headers.get('Content-Length','-1'))
     if not 1<=size<=512:return self.respond(400,{})
     obj=json.loads(self.rfile.read(size))
     token=obj['key'];score=obj['score']
     if not isinstance(token,str) or len(token)!=32 or any(c not in '0123456789abcdef' for c in token) or type(score)!=int or not 1<=score<=99999:return self.respond(400,{})
     uid=hashlib.sha256(token.encode()).hexdigest()
     me='Hop-'+uid[:8].upper()
     db.execute('INSERT INTO scores VALUES(?,?,?,?) ON CONFLICT(id) DO UPDATE SET best=excluded.best,changed=excluded.changed WHERE excluded.best>scores.best',(uid,me,score,int(time.time())))
    board=list(db.execute('SELECT name,best FROM scores ORDER BY best DESC,changed ASC,id LIMIT 7'))
   self.respond(200,dict(board=board,me=me))
  except (TypeError,KeyError,ValueError,UnicodeError):self.respond(400,{})
  except sqlite3.Error:self.respond(503,{})
 def log_message(self,*args):pass
if __name__=='__main__':
 ThreadingHTTPServer(('127.0.0.1',int(os.getenv('PORT','9124'))),Scores).serve_forever()
