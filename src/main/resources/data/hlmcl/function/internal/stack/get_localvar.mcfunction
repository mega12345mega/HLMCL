## include get
data modify storage hlmcl:data temp.1 set from storage hlmcl:data stack[-1]
data modify storage hlmcl:data stack[-1] set value 0
function %get% with storage hlmcl:data temp
