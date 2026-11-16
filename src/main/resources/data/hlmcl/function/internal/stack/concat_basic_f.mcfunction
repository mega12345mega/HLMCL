## include concat
data modify storage hlmcl:data temp.1 set from storage hlmcl:data stack[-1]
function %concat% with storage hlmcl:data temp
