$tellraw @a ["",{text:"HLMCL entrypoint '",color:red},{text:"$(entrypoint)",color:gold},{text:"' wasn't executed as argument '",color:red},{text:"$(type)",color:aqua}," ",{text:"$(arg)",color:gold},{text:"' was missing",color:red}]
data modify storage hlmcl:data exit_value set value -1
