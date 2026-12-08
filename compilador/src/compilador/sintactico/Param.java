/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package compilador.sintactico;

import compilador.simbolos.Type;

/**
 *
 * @author User
 */
public class Param {
    public Type type;
    public String name;

    public Param(Type type, String name) {
        this.type = type;
        this.name = name;
    }
}
