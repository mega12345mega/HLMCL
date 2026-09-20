$tellraw @a ["",{text:"HLMCL entrypoint '",color:red},{text:"$(entrypoint)",color:gold},{text:"' wasn't executed as argument '",color:red},{text:"$(type)",color:aqua}," ",{text:"$(arg)",color:gold},{text:"' was given a value of the wrong type: ",color:red},{storage:"hlmcl:data",nbt:"localvars.$(arg)"}]
data modify storage hlmcl:data exit_value set value -1
data remove storage hlmcl:data stack[-1]
