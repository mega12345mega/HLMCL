## include set
data modify storage hlmcl:data temp.1 set from storage hlmcl:data stack[-1]
data remove storage hlmcl:data stack[-1]
function %set% with storage hlmcl:data temp
