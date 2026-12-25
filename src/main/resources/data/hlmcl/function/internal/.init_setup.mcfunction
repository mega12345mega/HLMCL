execute unless data storage hlmcl:data globals run data modify storage hlmcl:data globals set value {}
execute unless data storage hlmcl:data globals.immortal run data modify storage hlmcl:data globals.immortal set value {}
$execute unless predicate {type:int_value_check,value:{type:storage,storage:"hlmcl:data",path:"program_id"},test:$(0)} run data modify storage hlmcl:data globals.program set value {}
$data modify storage hlmcl:data program_id set value $(0)
data modify storage hlmcl:data globals.runtime set value {}
