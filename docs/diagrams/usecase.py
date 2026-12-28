import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import Ellipse, FancyBboxPatch, FancyArrowPatch
C="#1B365D"; L="#334E68"
fig,ax=plt.subplots(figsize=(7.2,6.4),dpi=220); ax.set_xlim(0,100); ax.set_ylim(0,92); ax.axis('off')
ax.add_patch(FancyBboxPatch((22,2),60,84,boxstyle="round,pad=0,rounding_size=2",fill=False,ec=C,lw=1.2))
ax.text(51,88.5,"Release Readiness and Deployment Approval Portal",ha='center',va='center',fontsize=9,color=C,weight='bold')
ucs={ # key:(x,y,label,impl)
 'create':(46,78,"Create release candidate\n(UR-01, SR-01)",False),
 'check': (46,69,"Record check results\n(UR-02, SR-07)",False),
 'submit':(46,60,"Send for approval\n(SR-08)",False),
 'hist':  (46,49.5,"View release history\n(UR-06, SR-14)",False),
 'approve':(46,39,"Approve release candidate\n(UR-03, SR-02, SR-03)",True),
 'reject':(46,29,"Reject release candidate\n(SR-09)",False),
 'deploy':(46,19,"Record deployment\n(UR-04, SR-05)",True),
 'rollback':(46,9,"Record rollback with reason\n(UR-05, SR-06)",True),
 'second':(70.5,27,"Second approval for\ndata migration\n(SR-15, CHG-01)",True),
}
W={'second':19}
for k,(x,y,t,imp) in ucs.items():
    w=W.get(k,26)
    ax.add_patch(Ellipse((x,y),w,7.4 if k!='second' else 10.5,fill=True,fc="white",ec=L,lw=1.0,ls='-' if imp else (0,(4,3))))
    ax.text(x,y,t,ha='center',va='center',fontsize=6.6)
def actor(x,y,name):
    ax.add_patch(plt.Circle((x,y+5),1.4,fill=False,ec=C,lw=1.1))
    ax.plot([x,x],[y+3.6,y-1],color=C,lw=1.1); ax.plot([x-2.4,x+2.4],[y+2,y+2],color=C,lw=1.1)
    ax.plot([x,x-2],[y-1,y-4],color=C,lw=1.1); ax.plot([x,x+2],[y-1,y-4],color=C,lw=1.1)
    ax.text(x,y-6.3,name,ha='center',va='top',fontsize=7.2,color=C)
actor(9,66,"Developer\n(Author)"); actor(9,32,"Release Approver\n/ Tech Lead"); actor(92,18,"Operations\nLead")
def link(ax0,ay0,k,side):
    x,y=ucs[k][0],ucs[k][1]; w=W.get(k,26)/2
    ax.plot([ax0,x-w if side=='L' else x+w],[ay0,y],color=L,lw=0.8)
for k in ['create','check','submit','hist']: link(11.8,68,k,'L')
for k in ['approve','reject','hist']: link(11.8,34,k,'L')
for k in ['deploy','rollback']: link(89.2,20,k,'R')
# ops to history: route right side
ax.plot([89.2,59],[21,49.5],color=L,lw=0.8)
ax.add_patch(FancyArrowPatch((67,32.2),(56.5,35.6),arrowstyle='-|>',mutation_scale=9,color=L,lw=0.8,ls=(0,(3,2))))
ax.text(60.6,35.2,"«extend»\n[data migration]",ha="left",fontsize=5.6,color=L)
ax.text(51,-0.4,"Solid outline: implemented on main.   Dashed outline: specified in the SRS, not implemented yet.",ha='center',va='top',fontsize=6,color="#555555")
plt.savefig("usecase.png",bbox_inches='tight',pad_inches=0.08)
